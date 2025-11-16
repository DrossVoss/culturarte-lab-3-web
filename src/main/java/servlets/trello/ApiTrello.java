package servlets.trello;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Properties;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cliente mínimo para Trello que expone métodos de creación de board/list/card y
 * helpers para publicar propuestas. Usa reflexión para leer campos comunes.
 *
 * Versión mejorada del extractor de nombre del colaborador (más heurísticas y logging).
 */
public class ApiTrello {

    private final String key;
    private final String token;
    private final String base = "https://api.trello.com/1";
    private final String organizationId;

    public ApiTrello() throws IOException {
        Properties p = new Properties();
        try {
            p.load(getClass().getClassLoader().getResourceAsStream("trello.properties"));
        } catch (Exception e) {
            throw new IOException("No pude cargar trello.properties desde classpath: " + e.getMessage(), e);
        }
        this.key = p.getProperty("trello.key");
        this.token = p.getProperty("trello.token");
        this.organizationId = p.getProperty("trello.organizationId");
        if (this.key == null || this.token == null) {
            throw new IOException("trello.key o trello.token no definidos en trello.properties");
        }
    }

    // --- HTTP helper ---
    private String postForm(String urlStr, Map<String,String> params) throws IOException {
        URL url = new URL(urlStr);
        byte[] postDataBytes = buildFormData(params).getBytes("UTF-8");

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(20000);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        conn.setRequestProperty("Content-Length", String.valueOf(postDataBytes.length));

        try (DataOutputStream out = new DataOutputStream(conn.getOutputStream())) {
            out.write(postDataBytes);
            out.flush();
        }

        int code = conn.getResponseCode();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                (code >= 200 && code < 400) ? conn.getInputStream() : conn.getErrorStream(), "UTF-8"))) {
            StringBuilder resp = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) resp.append(line);
            return resp.toString();
        } finally {
            conn.disconnect();
        }
    }

    private String buildFormData(Map<String,String> params) throws UnsupportedEncodingException {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String,String> e : params.entrySet()) {
            if (!first) sb.append("&");
            first = false;
            sb.append(URLEncoder.encode(e.getKey(), "UTF-8"));
            sb.append("=");
            sb.append(URLEncoder.encode(e.getValue() == null ? "" : e.getValue(), "UTF-8"));
        }
        return sb.toString();
    }

    private String extractId(String json) {
        if (json == null) return null;
        Pattern p = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");
        Matcher m = p.matcher(json);
        if (m.find()) return m.group(1);
        return null;
    }

    private void addAuth(Map<String,String> m) {
        m.put("key", key);
        m.put("token", token);
    }

    // --- Trello operations ---
    public String createBoard(String boardName, String boardDesc) throws IOException {
        String url = base + "/boards";
        Map<String,String> params = new HashMap<>();
        params.put("name", boardName);
        if (boardDesc != null) params.put("desc", boardDesc);
        params.put("defaultLists", "true");
        if (this.organizationId != null && !this.organizationId.trim().isEmpty()) {
            params.put("idOrganization", this.organizationId.trim());
        }
        addAuth(params);
        String resp = postForm(url, params);
        System.out.println("ApiTrello RESPONSE (createBoard): " + resp);
        return extractId(resp);
    }

    public String createList(String boardId, String listName) throws IOException {
        String url = base + "/lists";
        Map<String,String> params = new HashMap<>();
        params.put("name", listName);
        params.put("idBoard", boardId);
        addAuth(params);
        String resp = postForm(url, params);
        System.out.println("ApiTrello RESPONSE (createList): " + resp);
        return extractId(resp);
    }

    public String createCard(String listId, String cardName, String desc) throws IOException {
        String url = base + "/cards";
        Map<String,String> params = new HashMap<>();
        params.put("idList", listId);
        params.put("name", cardName);
        if (desc != null) params.put("desc", desc);
        addAuth(params);
        String resp = postForm(url, params);
        System.out.println("ApiTrello RESPONSE (createCard): " + resp);
        return extractId(resp);
    }

    public boolean attachUrlToCard(String cardId, String fileUrl) throws IOException {
        if (fileUrl == null || fileUrl.isEmpty()) return false;
        String url = base + "/cards/" + URLEncoder.encode(cardId, "UTF-8") + "/attachments";
        Map<String,String> params = new HashMap<>();
        params.put("url", fileUrl);
        addAuth(params);
        String resp = postForm(url, params);
        System.out.println("ApiTrello RESPONSE (attachUrlToCard): " + resp);
        return resp != null && resp.contains("\"id\"");
    }

    // --- Helpers de reflexión ---
    private Object tryInvokeGetter(Object dto, String... candidateNames) {
        if (dto == null) return null;
        Class<?> cls = dto.getClass();
        for (String name : candidateNames) {
            if (name == null) continue;
            // probar método exacto, getX, isX
            String[] attempts = new String[] { name, "get" + capitalize(name), "is" + capitalize(name) };
            for (String mName : attempts) {
                try {
                    Method m = cls.getMethod(mName);
                    Object val = m.invoke(dto);
                    if (val != null) return val;
                } catch (NoSuchMethodException nsme) {
                    // siguiente intento
                } catch (Exception e) {
                    // ignorar y continuar
                }
            }
        }
        return null;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /**
     * Extrae nombre del colaborador mediante múltiples heurísticas.
     * Añade logging para ver qué se encontró en cada paso.
     */
    private String getColaboradorNombre(Object colaboracionObj) {
        if (colaboracionObj == null) return "colaborador";

        // 1) campos/métodos directos en la colaboración que ya devuelvan String
        String[] directCandidates = new String[] {
            "colaboradorNombre", "nombreColaborador", "nombre", "nick", "nickname", "nicknameColaborador",
            "colaboradorId", "idColaborador", "apodo", "usuario", "usuarioNick"
        };
        for (String cand : directCandidates) {
            try {
                Object v = tryInvokeGetter(colaboracionObj, cand);
                if (v instanceof String) {
                    String s = ((String) v).trim();
                    if (!s.isEmpty()) {
                        System.out.println("getColaboradorNombre: direct candidate '" + cand + "' -> '" + s + "'");
                        return s;
                    }
                } else if (v != null) {
                    // si devuelve un objeto, intentamos extraer nombre de ese objeto más abajo
                    System.out.println("getColaboradorNombre: direct candidate '" + cand + "' returned non-String (" + v.getClass().getSimpleName() + ")");
                }
            } catch (Exception e) {
                // ignore
            }
        }

        // 2) intentar obtener objeto colaborador (getColaborador, getColaboradorDTO, getUsuario, etc.)
        Object[] collaboratorObjCandidates = new Object[] {
            tryInvokeGetter(colaboracionObj, "colaborador", "getColaborador", "colaboradorDTO", "getColaboradorDTO", "usuario", "getUsuario", "colab", "getColab")
        };
        for (Object collabor : collaboratorObjCandidates) {
            if (collabor == null) continue;
            // si es String
            if (collabor instanceof String) {
                String s = ((String) collabor).trim();
                if (!s.isEmpty()) {
                    System.out.println("getColaboradorNombre: collaborator as String -> '" + s + "'");
                    return s;
                }
            } else {
                // intentar extraer nombre/nick desde el objeto
                String[] inside = new String[] {"nombre", "getNombre", "nick", "getNick", "nickname", "getNickname", "apellido", "getApellido", "username", "getUsername"};
                for (String in : inside) {
                    try {
                        Object val = tryInvokeGetter(collabor, in);
                        if (val != null) {
                            String s = val.toString().trim();
                            if (!s.isEmpty()) {
                                System.out.println("getColaboradorNombre: extracted from collaboratorObj (" + in + ") -> '" + s + "'");
                                return s;
                            }
                        }
                    } catch (Exception e) {
                        // ignore
                    }
                }
            }
        }

        // 3) intentar métodos ANY que devuelvan String y contengan 'nick', 'name', 'nombre' en su nombre
        try {
            Method[] methods = colaboracionObj.getClass().getMethods();
            for (Method m : methods) {
                String mn = m.getName().toLowerCase();
                if ((mn.contains("nick") || mn.contains("name") || mn.contains("nombre") || mn.contains("usuario") || mn.contains("apel")) 
                        && m.getParameterCount() == 0 && m.getReturnType() == String.class) {
                    try {
                        Object val = m.invoke(colaboracionObj);
                        if (val != null) {
                            String s = val.toString().trim();
                            if (!s.isEmpty()) {
                                System.out.println("getColaboradorNombre: heuristic method " + m.getName() + " -> '" + s + "'");
                                return s;
                            }
                        }
                    } catch (Exception e) {
                        // ignore
                    }
                }
            }
        } catch (Exception e) {
            // ignore
        }

        // 4) intentar leer campos públicos directamente
        try {
            Field[] fields = colaboracionObj.getClass().getFields();
            for (Field f : fields) {
                String fn = f.getName().toLowerCase();
                if (fn.contains("nombre") || fn.contains("nick") || fn.contains("usuario") || fn.contains("apel")) {
                    try {
                        Object fv = f.get(colaboracionObj);
                        if (fv != null) {
                            String s = fv.toString().trim();
                            if (!s.isEmpty()) {
                                System.out.println("getColaboradorNombre: public field " + f.getName() + " -> '" + s + "'");
                                return s;
                            }
                        }
                    } catch (Exception ex) {}
                }
            }
        } catch (Exception e) {
            // ignore
        }

        // 5) intentar parsear toString() del objeto buscando patrones como 'nick=XXX' o 'nombre=XXX' o 'nickname:XXX'
        try {
            String ts = colaboracionObj.toString();
            if (ts != null && !ts.isEmpty()) {
                // primero patrones tipo key=val o key:val
                Pattern p = Pattern.compile("(?:nick(?:name)?|nombre|nickname|usuario)\\s*[=:]\\s*([^,\\]\\}\\)\\s]+)", Pattern.CASE_INSENSITIVE);
                Matcher m = p.matcher(ts);
                if (m.find()) {
                    String cand = m.group(1).trim();
                    if (!cand.isEmpty()) {
                        System.out.println("getColaboradorNombre: parsed from toString pattern -> '" + cand + "' (toString='" + ts + "')");
                        return cand;
                    }
                }
                // segundo: intentar tomar primer bloque de texto legible (palabras con mayúsculas/minúsculas)
                Pattern p2 = Pattern.compile("([A-ZÀ-ÖØ-Ý][a-zà-öø-ÿ]+(?:\\s+[A-ZÀ-ÖØ-Ý][a-zà-öø-ÿ]+){0,3})");
                Matcher m2 = p2.matcher(ts);
                if (m2.find()) {
                    String cand2 = m2.group(1).trim();
                    if (!cand2.isEmpty()) {
                        System.out.println("getColaboradorNombre: parsed name-like from toString -> '" + cand2 + "' (toString='" + ts + "')");
                        return cand2;
                    }
                }
            }
        } catch (Exception e) {
            // ignore
        }

        // 6) último recurso: devolver "colaborador" (fallback)
        System.out.println("getColaboradorNombre: fallback -> 'colaborador' (no se pudo extraer nombre)");
        return "colaborador";
    }

    /**
     * Publica UNA propuesta en Trello: crea un board, lista y tarjetas a partir
     * de la lista de colaboraciones que le pases.
     */
    public void publishSingleProposal(Object proposalDTO, List<?> colaboraciones) throws Exception {
        Object titleO = tryInvokeGetter(proposalDTO, "titulo", "getTitulo", "tituloPropuesta", "getTituloPropuesta", "nombre");
        Object descO = tryInvokeGetter(proposalDTO, "descripcion", "getDescripcion", "desc", "getDesc");
        Object imagenO = tryInvokeGetter(proposalDTO, "imagen", "imagenUrl", "imagenPath", "imagenBytes", "getImagen");

        String title = titleO != null ? titleO.toString() : "Propuesta sin título";
        String desc = descO != null ? descO.toString() : "";

        String boardId = createBoard(title, desc);
        String listId = createList(boardId, "Colaboraciones");

        if (colaboraciones != null) {
            for (Object c : colaboraciones) {
                String nombreColaborador = getColaboradorNombre(c);
                Object monto = tryInvokeGetter(c, "montoAportado", "monto", "montoAport", "getMonto");
                Object fecha = tryInvokeGetter(c, "fecha", "fechaAporte", "getFecha");
                Object tipoRetorno = tryInvokeGetter(c, "tipoRetorno", "tipo", "getTipoRetorno", "getTipo");

                String cardName = nombreColaborador + " - " + (monto != null ? monto.toString() : "");
                StringBuilder cardDesc = new StringBuilder();
                if (fecha != null) cardDesc.append("Fecha: ").append(fecha.toString()).append("\n");
                if (monto != null) cardDesc.append("Monto: ").append(monto.toString()).append("\n");
                if (tipoRetorno != null && tipoRetorno.toString().trim().length() > 0) {
                    cardDesc.append("Tipo Retorno: ").append(tipoRetorno.toString()).append("\n");
                }

                String cardId = createCard(listId, cardName, cardDesc.toString());

                try {
                    if (imagenO != null) {
                        if (imagenO instanceof String) {
                            String imageUrl = (String) imagenO;
                            if (!imageUrl.trim().isEmpty()) attachUrlToCard(cardId, imageUrl);
                        } else if (imagenO instanceof byte[]) {
                            System.err.println("IMAGEN es byte[] para la propuesta '" + title + "'. No se sube desde aquí.");
                        } else {
                            Object maybeUrl = tryInvokeGetter(imagenO, "url", "getUrl", "path");
                            if (maybeUrl != null) attachUrlToCard(cardId, maybeUrl.toString());
                        }
                    }
                } catch (Exception e) {
                    System.err.println("No se pudo adjuntar imagen a card " + cardId + " : " + e.getMessage());
                }
            }
        }
    }
}
