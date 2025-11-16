package servlets;

import clienteWS.IctrlServicio;
import clienteWS.IctrlServicioService;
import clienteWS.PropuestaDTO;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLDecoder;
import java.sql.*;
import java.util.Optional;
import java.util.Locale;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/**
 * Servlet actualizado para /constancia
 */
@WebServlet(name = "ConstanciaServlet", urlPatterns = {"/constancia"})
public class ConstanciaServlet extends HttpServlet {

    private static final String DEFAULT_JDBC_URL = "jdbc:mysql://127.0.0.1:3307/culturarte?serverTimezone=UTC";
    private static final String DEFAULT_JDBC_USER = "app";
    private static final String DEFAULT_JDBC_PASS = "app123";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String proposalParam = request.getParameter("proposal");
        String collabParam = request.getParameter("collab");
        String dateParam = request.getParameter("date");

        if (proposalParam == null || collabParam == null || dateParam == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Faltan parámetros: proposal, collab y date son requeridos.");
            return;
        }

        // decode pluses/spaces and other encodings
        String title = URLDecoder.decode(proposalParam.replace("+", " "), "UTF-8").trim();
        String collab = URLDecoder.decode(collabParam.replace("+", " "), "UTF-8").trim();
        String dateStr = URLDecoder.decode(dateParam, "UTF-8").trim(); // formato esperado: YYYY-MM-DD

        System.out.println("[CONSTANCIA] request -> title='" + title + "', collab='" + collab + "', date='" + dateStr + "'");

        // 1) Intento WS rápido (solo para obtener proponente nickname si está disponible)
        Optional<ConstanciaData> maybe = lookupViaWs(title, collab, dateStr);

        // 2) DB fallback (más fiable para monto / nombre del proponente)
        Optional<ConstanciaData> fromDb = lookupViaDb(title, collab, dateStr);
        if (fromDb.isPresent()) {
            maybe = fromDb;
            System.out.println("[CONSTANCIA] Using DB strict result");
        } else {
            System.out.println("[CONSTANCIA] DB strict returned empty; keeping WS result (if any) and trying to enrich");
            // si ws devolvió solo proponente nick, intentar completar con DB
            if (maybe.isPresent()) {
                ConstanciaData d = maybe.get();
                if ((d.proponentName == null || d.proponentName.isBlank()) && d.proponentNickname != null) {
                    UserInfo ui = dbLookupUserInfo(d.proponentNickname);
                    if (ui != null) {
                        d.proponentName = ui.name != null ? ui.name : d.proponentNickname;
                        d.proponentEmail = ui.email;
                        System.out.println("[CONSTANCIA] Filled proponentName from DB for nick=" + d.proponentNickname + " -> " + d.proponentName);
                    }
                }
            }
        }

        if (maybe.isPresent()) {
            ConstanciaData data = maybe.get();

            // Si proponente aún null, intentar desde propuesta (fallback adicional)
            if ((data.proponentName == null || data.proponentName.isBlank()) && (data.proponentNickname == null || data.proponentNickname.isBlank())) {
                // intentar obtener nickname del proponente desde tabla propuesta
                UserInfo pi = dbLookupProponentFromPropuesta(title);
                if (pi != null) {
                    data.proponentNickname = pi.nickname;
                    data.proponentName = pi.name;
                    data.proponentEmail = pi.email;
                    System.out.println("[CONSTANCIA] Retrieved proponent from propuesta table: nick=" + pi.nickname + " name=" + pi.name);
                }
            }

            // Si el nombre está vacío pero tenemos nickname, rellenar con usuario
            if ((data.proponentName == null || data.proponentName.isBlank()) && data.proponentNickname != null) {
                UserInfo ui = dbLookupUserInfo(data.proponentNickname);
                if (ui != null) {
                    data.proponentName = ui.name != null ? ui.name : data.proponentNickname;
                    data.proponentEmail = ui.email;
                    System.out.println("[CONSTANCIA] Retrieved proponent info by nickname: " + data.proponentNickname);
                }
            }

            // Si monto aún nulo, intentar buscar la última colaboración para esa propuesta+colaborador
            if (data.amount == null) {
                BigDecimal fallbackAmount = findLatestCollaborationAmount(title, collab);
                if (fallbackAmount != null) {
                    data.amount = fallbackAmount;
                    System.out.println("[CONSTANCIA] Found fallback amount from latest collaboration: " + fallbackAmount);
                } else {
                    System.out.println("[CONSTANCIA] No fallback amount found");
                }
            }

            // Formatear monto para mostrar en JSP (string)
            String amountStr = "N/D";
            if (data.amount != null) {
                BigDecimal rounded = data.amount.setScale(2, RoundingMode.HALF_UP);
                // simple formateo sin locale complejo: $ 1234.00
                amountStr = "$ " + rounded.toPlainString();
            }

            // seguridad: si no hay nombre, mostrar nickname
            if (data.proponentName == null || data.proponentName.isBlank()) {
                data.proponentName = (data.proponentNickname != null ? data.proponentNickname : "Proponente");
            }

            request.setAttribute("title", data.title);
            request.setAttribute("proponenteNickname", data.proponentNickname);
            request.setAttribute("proponentName", data.proponentName);
            request.setAttribute("proponentEmail", data.proponentEmail);
            request.setAttribute("collaboratorNickname", data.collaboratorNickname);
            request.setAttribute("collaboratorEmail", data.collaboratorEmail);
            request.setAttribute("amount", data.amount);          // BigDecimal (opcional)
            request.setAttribute("amountStr", amountStr);         // String formateado para mostrar
            request.setAttribute("paymentDate", data.paymentDateStr);
            request.getRequestDispatcher("/constancia.jsp").forward(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "No se encontró la colaboración solicitada para propuesta='" + title + "' colaborador='" + collab + "' fecha='" + dateStr + "'.");
        }
    }

    // ---------- WS lookup (best effort) ----------
    private Optional<ConstanciaData> lookupViaWs(String title, String collab, String dateStr) {
        try {
            System.setProperty("file.encoding", "UTF-8");
            IctrlServicioService service = new IctrlServicioService();
            IctrlServicio port = service.getIctrlServicioPort();

            PropuestaDTO p = port.buscoPropuestaDTO(title);
            if (p == null) return Optional.empty();

            String proponenteNick = null;
            try {
                java.lang.reflect.Method m = p.getClass().getMethod("getProponente");
                Object val = m.invoke(p);
                if (val instanceof String) proponenteNick = ((String) val).trim();
            } catch (Throwable t) {
                // ignore
            }

            ConstanciaData d = new ConstanciaData();
            d.title = title;
            d.proponentNickname = proponenteNick;
            d.proponentName = null;
            d.proponentEmail = null;
            d.collaboratorNickname = collab;
            d.collaboratorEmail = null;
            d.amount = null;
            d.paymentDateStr = dateStr;
            return Optional.of(d);

        } catch (Throwable t) {
            // WS no disponible o error — usar DB fallback
            System.out.println("[DEBUG] WS lookup failed: " + t.getMessage());
            return Optional.empty();
        }
    }

    // ---------- DB fallback: consulta colaboracion + usuario + propuesta ----------
    private Optional<ConstanciaData> lookupViaDb(String title, String collab, String dateStr) {
        String jdbcUrl = System.getenv().getOrDefault("JDBC_URL", DEFAULT_JDBC_URL);
        String jdbcUser = System.getenv().getOrDefault("JDBC_USER", DEFAULT_JDBC_USER);
        String jdbcPass = System.getenv().getOrDefault("JDBC_PASS", DEFAULT_JDBC_PASS);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Throwable ignore) {}

        // Usa DATE(c.fecha) = ? para coincidir por día (evita diferencias por hora)
        // Selecciona varias variantes de monto por si la columna tiene otro nombre/casing en la BD
        String sql = "SELECT c.*, " +
                "u.nickname AS collaborator_nick, u.correo AS collaborator_email, " +
                "p.proponente_id AS proponent_nick, up.nombre AS proponent_name, up.correo AS proponent_email " +
                "FROM colaboracion c " +
                "LEFT JOIN usuario u ON c.colaborador_id = u.nickname " +
                "LEFT JOIN propuesta p ON c.propuesta_titulo = p.titulo " +
                "LEFT JOIN usuario up ON p.proponente_id = up.nickname " +
                "WHERE c.propuesta_titulo = ? AND c.colaborador_id = ? AND DATE(c.fecha) = ?";

        try (Connection con = DriverManager.getConnection(jdbcUrl, jdbcUser, jdbcPass);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, collab);
            ps.setString(3, dateStr);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal amount = extractAmountFromResultSet(rs);
                    Date fecha = rs.getDate("fecha");
                    String fechaStrFromDb = (fecha != null) ? fecha.toString() : dateStr;

                    ConstanciaData d = new ConstanciaData();
                    d.title = title;
                    d.collaboratorNickname = rs.getString("collaborator_nick");
                    d.collaboratorEmail = rs.getString("collaborator_email");
                    d.amount = amount;
                    d.paymentDateStr = fechaStrFromDb;
                    d.proponentNickname = safeGet(rs, "proponent_nick");
                    d.proponentName = safeGet(rs, "proponent_name");
                    d.proponentEmail = safeGet(rs, "proponent_email");

                    System.out.println("[CONSTANCIA] Strict DB hit for exact date/title -> amount=" + amount + " proponent=" + d.proponentName);
                    return Optional.of(d);
                }
            }

            // Si no hay fila exacta por fecha, intentar buscar cualquier colaboración de ese colaborador en esa propuesta (última)
            String sqlAny = "SELECT c.*, " +
                    "u.nickname AS collaborator_nick, u.correo AS collaborator_email, " +
                    "p.proponente_id AS proponent_nick, up.nombre AS proponent_name, up.correo AS proponent_email " +
                    "FROM colaboracion c " +
                    "LEFT JOIN usuario u ON c.colaborador_id = u.nickname " +
                    "LEFT JOIN propuesta p ON c.propuesta_titulo = p.titulo " +
                    "LEFT JOIN usuario up ON p.proponente_id = up.nickname " +
                    "WHERE c.propuesta_titulo = ? AND c.colaborador_id = ? ORDER BY c.fecha DESC LIMIT 1";

            try (PreparedStatement ps2 = con.prepareStatement(sqlAny)) {
                ps2.setString(1, title);
                ps2.setString(2, collab);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    if (rs2.next()) {
                        BigDecimal amount = extractAmountFromResultSet(rs2);
                        Date fecha = rs2.getDate("fecha");
                        String fechaStrFromDb = (fecha != null) ? fecha.toString() : dateStr;

                        ConstanciaData d = new ConstanciaData();
                        d.title = title;
                        d.collaboratorNickname = rs2.getString("collaborator_nick");
                        d.collaboratorEmail = rs2.getString("collaborator_email");
                        d.amount = amount;
                        d.paymentDateStr = fechaStrFromDb;
                        d.proponentNickname = safeGet(rs2, "proponent_nick");
                        d.proponentName = safeGet(rs2, "proponent_name");
                        d.proponentEmail = safeGet(rs2, "proponent_email");
                        System.out.println("[CONSTANCIA] Loose DB hit (latest collaboration) -> amount=" + amount + " proponent=" + d.proponentName);
                        return Optional.of(d);
                    }
                }
            }

            // Si aún no hay colaboracion, al menos devolver datos del proponente desde propuesta
            String sqlProp = "SELECT p.proponente_id AS proponent_nick, up.nombre AS proponent_name, up.correo AS proponent_email " +
                    "FROM propuesta p LEFT JOIN usuario up ON p.proponente_id = up.nickname WHERE p.titulo = ?";
            try (PreparedStatement ps3 = con.prepareStatement(sqlProp)) {
                ps3.setString(1, title);
                try (ResultSet rs3 = ps3.executeQuery()) {
                    if (rs3.next()) {
                        ConstanciaData d = new ConstanciaData();
                        d.title = title;
                        d.collaboratorNickname = collab;
                        d.collaboratorEmail = null;
                        d.amount = null;
                        d.paymentDateStr = dateStr;
                        d.proponentNickname = rs3.getString("proponent_nick");
                        d.proponentName = rs3.getString("proponent_name");
                        d.proponentEmail = rs3.getString("proponent_email");
                        System.out.println("[CONSTANCIA] Found proponente from propuesta table -> nick=" + d.proponentNickname + " name=" + d.proponentName);
                        return Optional.of(d);
                    }
                }
            }

        } catch (SQLException ex) {
            System.err.println("[CONSTANCIA] SQL error (strict): " + ex.getMessage());
            ex.printStackTrace();
        }
        return Optional.empty();
    }

    // helper: intenta extraer monto probando varios nombres y tipos (double, BigDecimal, String)
    private BigDecimal extractAmountFromResultSet(ResultSet rs) {
        String[] amountCols = {"MONTOAPORTADO", "montoAportado", "monto_aportado", "monto", "cantidad", "montoA", "montoB"};
        try {
            ResultSetMetaData md = rs.getMetaData();
            for (String col : amountCols) {
                // comprobar existencia de columna (insensible a mayúsculas)
                boolean exists = false;
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    String label = md.getColumnLabel(i);
                    String name = md.getColumnName(i);
                    if ((label != null && label.equalsIgnoreCase(col)) || (name != null && name.equalsIgnoreCase(col))) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) continue;

                try {
                    // primero intentar BigDecimal directo
                    Object obj = rs.getObject(col);
                    if (obj == null) continue;
                    if (obj instanceof BigDecimal) {
                        return (BigDecimal) obj;
                    } else if (obj instanceof Number) {
                        return BigDecimal.valueOf(((Number) obj).doubleValue());
                    } else {
                        // intentar parsear string (remover comas, espacios)
                        String s = rs.getString(col);
                        if (s != null) {
                            s = s.replaceAll("[\\s]", "").replace(",", "");
                            if (!s.isBlank()) {
                                try {
                                    return new BigDecimal(s);
                                } catch (NumberFormatException nfe) {
                                    // intentar parseDouble
                                    try {
                                        double dv = Double.parseDouble(s);
                                        return BigDecimal.valueOf(dv);
                                    } catch (Throwable t) { /* ignore */ }
                                }
                            }
                        }
                    }
                } catch (SQLException ex) {
                    // intentar siguiente columna
                }
            }
        } catch (SQLException e) {
            // ignore
        }
        return null;
    }

    // Busca la última colaboración para title+collab y devuelve monto si la hay
    private BigDecimal findLatestCollaborationAmount(String title, String collab) {
        String jdbcUrl = System.getenv().getOrDefault("JDBC_URL", DEFAULT_JDBC_URL);
        String jdbcUser = System.getenv().getOrDefault("JDBC_USER", DEFAULT_JDBC_USER);
        String jdbcPass = System.getenv().getOrDefault("JDBC_PASS", DEFAULT_JDBC_PASS);

        try { Class.forName("com.mysql.cj.jdbc.Driver"); } catch (Throwable ignore) {}

        String sql = "SELECT c.* FROM colaboracion c WHERE c.propuesta_titulo = ? AND c.colaborador_id = ? ORDER BY c.fecha DESC LIMIT 1";
        try (Connection con = DriverManager.getConnection(jdbcUrl, jdbcUser, jdbcPass);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, collab);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal amt = extractAmountFromResultSet(rs);
                    System.out.println("[CONSTANCIA] findLatestCollaborationAmount -> found row, amount=" + amt);
                    return amt;
                }
            }
        } catch (SQLException ex) {
            System.err.println("[CONSTANCIA] SQL error (findLatestCollaborationAmount): " + ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }

    // helper para obtener nombre/email de usuario por nickname
    private UserInfo dbLookupUserInfo(String nickname) {
        if (nickname == null) return null;
        String jdbcUrl = System.getenv().getOrDefault("JDBC_URL", DEFAULT_JDBC_URL);
        String jdbcUser = System.getenv().getOrDefault("JDBC_USER", DEFAULT_JDBC_USER);
        String jdbcPass = System.getenv().getOrDefault("JDBC_PASS", DEFAULT_JDBC_PASS);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Throwable ignore) {}

        String sql = "SELECT nickname, nombre, correo FROM usuario WHERE nickname = ? LIMIT 1";
        try (Connection c = DriverManager.getConnection(jdbcUrl, jdbcUser, jdbcPass);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nickname);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserInfo ui = new UserInfo();
                    ui.nickname = rs.getString("nickname");
                    ui.name = rs.getString("nombre");
                    ui.email = rs.getString("correo");
                    return ui;
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    // helper: intentar sacar proponente desde tabla propuesta si no hay otra info
    private UserInfo dbLookupProponentFromPropuesta(String title) {
        String jdbcUrl = System.getenv().getOrDefault("JDBC_URL", DEFAULT_JDBC_URL);
        String jdbcUser = System.getenv().getOrDefault("JDBC_USER", DEFAULT_JDBC_USER);
        String jdbcPass = System.getenv().getOrDefault("JDBC_PASS", DEFAULT_JDBC_PASS);
        try { Class.forName("com.mysql.cj.jdbc.Driver"); } catch (Throwable ignore) {}
        String sql = "SELECT p.proponente_id AS proponent_nick, up.nombre AS proponent_name, up.correo AS proponent_email " +
                "FROM propuesta p LEFT JOIN usuario up ON p.proponente_id = up.nickname WHERE p.titulo = ? LIMIT 1";
        try (Connection con = DriverManager.getConnection(jdbcUrl, jdbcUser, jdbcPass);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserInfo ui = new UserInfo();
                    ui.nickname = rs.getString("proponent_nick");
                    ui.name = rs.getString("proponent_name");
                    ui.email = rs.getString("proponent_email");
                    return ui;
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    private String safeGet(ResultSet rs, String col) {
        try {
            return rs.getString(col);
        } catch (SQLException ex) {
            return null;
        }
    }

    // small holders
    private static class ConstanciaData {
        String title;
        String proponentNickname;
        String proponentName;
        String proponentEmail;
        String collaboratorNickname;
        String collaboratorEmail;
        BigDecimal amount;
        String paymentDateStr;
    }

    private static class UserInfo {
        String nickname;
        String name;
        String email;
    }
}
