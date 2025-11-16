package servlets;

import clienteWS.IctrlServicio;
import clienteWS.IctrlServicioService;
import clienteWS.PropuestaDTO;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * RecomendacionesServlet - versión mejorada de extracción de datos de PropuestaDTO
 * - Detecta listas de colaboradores/favoritos (getColaboraciones(), getFavoritos())
 * - Detecta montos recaudado/objetivo y calcula % de financiación
 * - Detecta getters numéricos directos
 * - Logea qué método se usó para cada campo
 * - Ordena por score y limita a top 10
 */
@WebServlet(name = "RecomendacionesServlet", urlPatterns = {"/RecomendacionesServlet"})
public class RecomendacionesServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(RecomendacionesServlet.class.getName());

    public static class Recommendation {
        private final PropuestaDTO propuesta;
        private final int score;
        private final Map<String, Object> debug; // para info adicional (opcional)

        public Recommendation(PropuestaDTO propuesta, int score, Map<String, Object> debug) {
            this.propuesta = propuesta;
            this.score = score;
            this.debug = debug;
        }

        public PropuestaDTO getPropuesta() {
            return propuesta;
        }

        public int getScore() {
            return score;
        }

        public Map<String, Object> getDebug() {
            return debug;
        }
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);

        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            response.sendRedirect("index.jsp");
            return;
        }

        String nick = (String) sesion.getAttribute("usuarioLogueado");
        if (nick == null) {
            response.sendRedirect("index.jsp");
            return;
        }

        // Conexión al Web Service
        System.setProperty("file.encoding", "UTF-8");
        IctrlServicioService service = new IctrlServicioService();
        IctrlServicio port = service.getIctrlServicioPort();

        List<PropuestaDTO> recomendadas = port.recomendarPropuestas(nick);
        if (recomendadas == null) recomendadas = new ArrayList<>();

        LOGGER.info("NICK = " + nick + ", recomendadas.size() = " + recomendadas.size());

        List<Recommendation> recomendadasConScore = new ArrayList<>();

        for (PropuestaDTO p : recomendadas) {
            Map<String, Object> debug = new HashMap<>();
            String titulo = safeInvokeString(p, "getTitulo");
            debug.put("titulo", titulo);

            // 1) COLABORADORES
            int colaboradores = extractCollaboratorsCount(p, debug);

            // 2) FAVORITOS
            int favoritos = extractFavoritesCount(p, debug);

            // 3) % FINANCIACIÓN
            double financiPercent = extractFinancingPercent(p, debug);

            // 4) puntajeFinanci según reglas
            int puntajeFinanci = 0;
            if (financiPercent >= 0) {
                if (financiPercent <= 25.0) puntajeFinanci = 1;
                else if (financiPercent <= 50.0) puntajeFinanci = 2;
                else if (financiPercent <= 75.0) puntajeFinanci = 3;
                else puntajeFinanci = 4;
            }

            int totalScore = colaboradores + puntajeFinanci + favoritos;

            // debug logs
            LOGGER.info("Propuesta: " + titulo
                    + " | colaboradores=" + colaboradores
                    + " | fav=" + favoritos
                    + " | financi%=" + (financiPercent >= 0 ? String.format("%.2f", financiPercent) : "n/d")
                    + " | puntajeFinanci=" + puntajeFinanci
                    + " | totalScore=" + totalScore);

            debug.put("colaboradores", colaboradores);
            debug.put("favoritos", favoritos);
            debug.put("financiPercent", financiPercent);
            debug.put("puntajeFinanci", puntajeFinanci);

            recomendadasConScore.add(new Recommendation(p, totalScore, debug));
        }

        // Orden descendente por score y limitar a top 10
        recomendadasConScore.sort(Comparator.comparingInt(Recommendation::getScore).reversed());
        if (recomendadasConScore.size() > 10) {
            recomendadasConScore = recomendadasConScore.subList(0, 10);
        }

        request.setAttribute("recomendadas", recomendadas);
        request.setAttribute("recomendadasConScore", recomendadasConScore);

        // Forward to index.jsp
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }

    // ----------------------
    // Extracciones inteligentes
    // ----------------------

    private static int extractCollaboratorsCount(PropuestaDTO p, Map<String, Object> debug) {
        try {
            // 1) buscar getColaboraciones() que devuelva List
            Method m = findMethodIgnoreCase(p.getClass(), "getColaboraciones");
            if (m != null && java.util.List.class.isAssignableFrom(m.getReturnType())) {
                Object val = m.invoke(p);
                int size = (val == null) ? 0 : ((List) val).size();
                debug.put("colaboraciones_method", m.getName());
                debug.put("colaboraciones_size", size);
                return size;
            }
            // 2) buscar getters que contengan "colabor" y devuelvan Number/String
            int byName = findIntByNamePatterns(p, new String[]{"colabor", "colab", "numColab", "cantColab"});
            if (byName != Integer.MIN_VALUE) {
                debug.put("colaboraciones_method", "numeric-getter-detected");
                debug.put("colaboraciones_value", byName);
                return byName;
            }
        } catch (Exception ex) {
            LOGGER.warning("extractCollaboratorsCount error: " + ex.getMessage());
        }
        debug.put("colaboraciones_method", "none-found");
        return 0;
    }

    private static int extractFavoritesCount(PropuestaDTO p, Map<String, Object> debug) {
        try {
            // 1) buscar getFavoritos() que devuelva List
            Method m = findMethodIgnoreCase(p.getClass(), "getFavoritos");
            if (m != null && java.util.List.class.isAssignableFrom(m.getReturnType())) {
                Object val = m.invoke(p);
                int size = (val == null) ? 0 : ((List) val).size();
                debug.put("favoritos_method", m.getName());
                debug.put("favoritos_size", size);
                return size;
            }
            // 2) buscar getters que contengan "favor" y devuelvan Number/String
            int byName = findIntByNamePatterns(p, new String[]{"favorit", "fav", "numFav", "cantFav"});
            if (byName != Integer.MIN_VALUE) {
                debug.put("favoritos_method", "numeric-getter-detected");
                debug.put("favoritos_value", byName);
                return byName;
            }
        } catch (Exception ex) {
            LOGGER.warning("extractFavoritesCount error: " + ex.getMessage());
        }
        debug.put("favoritos_method", "none-found");
        return 0;
    }

    private static double extractFinancingPercent(PropuestaDTO p, Map<String, Object> debug) {
        try {
            // 1) buscar getters directos de porcentaje (nombres comunes)
            String[] percNames = new String[]{
                "getPorcentajeFinanciacion", "getFinanciacionPorcentaje", "getPorcentajeFinanciado",
                "getPorcFinanc", "getFinanciadoPercent", "getPorcentaje"
            };
            for (String nm : percNames) {
                Method m = findMethodIgnoreCase(p.getClass(), nm);
                if (m != null) {
                    Object val = m.invoke(p);
                    Double d = asDouble(val);
                    if (d != null) {
                        debug.put("financi_method", m.getName());
                        debug.put("financi_value", d);
                        return d;
                    }
                }
            }

            // 2) buscar recaudado/recaudacion/recaudadoMonto / objetivo/meta/montoObjetivo
            Double recaudado = findDoubleByNamePatterns(p, new String[]{"recaud", "obten", "recaudado", "montoObten", "montoRecaud"});
            Double objetivo = findDoubleByNamePatterns(p, new String[]{"meta", "objetiv", "montoMeta", "montoObjetivo", "presupuesto", "montoObjet"});

            if (recaudado != null && objetivo != null && objetivo > 0) {
                double percent = (recaudado * 100.0) / objetivo;
                debug.put("financi_method", "computed_from_recaudado_objetivo");
                debug.put("recaudado", recaudado);
                debug.put("objetivo", objetivo);
                debug.put("financi_value", percent);
                return percent;
            }

            // 3) si no aparece, intentamos buscar cualquier getter con "financ" que devuelva Number
            Double anyFin = findDoubleByNamePatternsNullable(p, new String[]{"financ", "recaud", "obten", "porc"});
            if (anyFin != null) {
                debug.put("financi_method", "heuristic_any");
                debug.put("financi_value", anyFin);
                return anyFin;
            }

        } catch (Exception ex) {
            LOGGER.warning("extractFinancingPercent error: " + ex.getMessage());
        }
        debug.put("financi_method", "none-found");
        return -1.0; // indica no disponible
    }

    // ----------------------
    // Helpers reflection
    // ----------------------

    private static Method findMethodIgnoreCase(Class<?> cls, String methodNameExact) {
        try {
            for (Method m : cls.getMethods()) {
                if (m.getName().equalsIgnoreCase(methodNameExact)) {
                    return m;
                }
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }

    private static int findIntByNamePatterns(Object obj, String[] patterns) {
        try {
            for (String pat : patterns) {
                for (Method m : obj.getClass().getMethods()) {
                    if (!m.getName().startsWith("get")) continue;
                    if (m.getParameterCount() > 0) continue;
                    if (m.getName().toLowerCase().contains(pat.toLowerCase())) {
                        Object v = m.invoke(obj);
                        if (v == null) continue;
                        if (v instanceof Number) return ((Number) v).intValue();
                        if (v instanceof String) {
                            String s = ((String) v).trim();
                            if (!s.isEmpty()) {
                                try { return (int) Double.parseDouble(s); } catch (Exception ex) {}
                            }
                        }
                        if (v instanceof java.util.List) {
                            return ((List) v).size();
                        }
                    }
                }
            }
        } catch (Exception e) {
            // ignore
        }
        return Integer.MIN_VALUE; // indica "no encontrado"
    }

    private static Double findDoubleByNamePatterns(Object obj, String[] patterns) {
        try {
            for (String pat : patterns) {
                for (Method m : obj.getClass().getMethods()) {
                    if (!m.getName().startsWith("get")) continue;
                    if (m.getParameterCount() > 0) continue;
                    if (m.getName().toLowerCase().contains(pat.toLowerCase())) {
                        Object v = m.invoke(obj);
                        Double d = asDouble(v);
                        if (d != null) return d;
                    }
                }
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }

    // similar but acepta 0 or negative as found (returns null only if nothing)
    private static Double findDoubleByNamePatternsNullable(Object obj, String[] patterns) {
        return findDoubleByNamePatterns(obj, patterns);
    }

    private static Double asDouble(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).doubleValue();
        if (v instanceof String) {
            String s = ((String) v).trim().replaceAll("[^0-9\\.,\\-]", "");
            if (s.isEmpty()) return null;
            // normalize comma decimal
            s = s.replace(',', '.');
            try {
                return Double.parseDouble(s);
            } catch (Exception ex) {
                return null;
            }
        }
        return null;
    }

    private static String safeInvokeString(Object obj, String methodName) {
        try {
            Method m = obj.getClass().getMethod(methodName);
            Object v = m.invoke(obj);
            return v == null ? null : v.toString();
        } catch (Exception e) {
            return null;
        }
    }

    // ----------------------
    // Fin
    // ----------------------

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
        response.sendRedirect("RecomendacionesServlet");
    }

    @Override
    public String getServletInfo() {
        return "Servlet mejorado para recomendaciones con cálculo de puntaje robusto.";
    }
}
