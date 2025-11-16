package servlets;

import servlets.trello.ApiTrello;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import clienteWS.IctrlServicio;
import clienteWS.IctrlServicioService;
import clienteWS.UsuarioDTO;

/**
 * publicarTrelloServlet - versión con helpers internos para obtener colaboraciones
 * y filtrando solo propuestas del proponente logeado.
 */
@WebServlet(name = "publicarTrelloServlet", urlPatterns = {"/publicarTrelloServlet"})
public class publicarTrelloServlet extends HttpServlet {

    private Object invokeCompatibleMethod(Object target, List<String> candidateNames, Class<?>[] paramTypes, Object[] args) {
        if (target == null) return null;
        Class<?> cls = target.getClass();
        for (String name : candidateNames) {
            try {
                Method m = cls.getMethod(name, paramTypes);
                return m.invoke(target, args);
            } catch (NoSuchMethodException nsme) {
                // siguiente candidato
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
        return null;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("publicarTrelloServlet: doPost invoked");

        request.setCharacterEncoding("UTF-8");
        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            System.out.println("publicarTrelloServlet: session is NULL -> redirect to inicioSesion.jsp");
            response.sendRedirect("inicioSesion.jsp");
            return;
        }

        UsuarioDTO usuarioDTO = (UsuarioDTO) sesion.getAttribute("usuarioObjeto");
        if (usuarioDTO == null) {
            System.out.println("publicarTrelloServlet: usuarioObjeto en session es NULL -> redirect to inicioSesion.jsp");
            response.sendRedirect("inicioSesion.jsp");
            return;
        }

        String nickname = usuarioDTO.getNickname();
        System.out.println("publicarTrelloServlet: usuario nickname = " + nickname);

        IctrlServicioService service = new IctrlServicioService();
        IctrlServicio port = service.getIctrlServicioPort();

        try {
            System.out.println("publicarTrelloServlet: creando ApiTrello...");
            ApiTrello api = new ApiTrello();
            System.out.println("publicarTrelloServlet: ApiTrello creado correctamente");

            // Intentar obtener propuestas del proponente logeado
            List<String> candidatoListarPropuestas = Arrays.asList(
                    "listarPropuestasPorProponente",
                    "listarPropuestasDTOPorProponente",
                    "listarPropuestaDTOPorProponente",
                    "listarPropuestasPorProponenteDTO"
            );

            Object result = invokeCompatibleMethod(port, candidatoListarPropuestas, new Class[]{String.class}, new Object[]{nickname});

            // fallback: obtener todas las propuestas y filtrar
            if (result == null) {
                result = invokeCompatibleMethod(port, Arrays.asList("listarPropuestasDTO", "listarPropuestas", "listarPropuestaDTO"), new Class[]{}, new Object[]{});
            }

            if (result == null) {
                System.out.println("publicarTrelloServlet: No pude encontrar método para listar propuestas (reflection).");
                request.setAttribute("error", "No pude obtener propuestas del proponente.");
                request.getRequestDispatcher("error.jsp").forward(request, response);
                return;
            }

            List<?> propuestas = (List<?>) result;

            // ---------------- FILTRADO: SOLO PROPUESTAS DEL USUARIO LOGEADO ----------------
            List<Object> propuestasFiltradas = new ArrayList<>();
            for (Object p : propuestas) {
                String propNick = tryGetValue(p, "proponenteNickname", "proponente", "proponenteNick", "getProponenteNickname", "getProponente").toString();
                if (propNick != null && propNick.equalsIgnoreCase(nickname)) {
                    propuestasFiltradas.add(p);
                }
            }

            System.out.println("publicarTrelloServlet: cantidad propuestas a publicar para " + nickname + ": " + propuestasFiltradas.size());

            for (Object prop : propuestasFiltradas) {
                String propTitulo = null;
                Object t = tryGetValue(prop, "titulo", "getTitulo", "getNombre", "nombre");
                if (t != null) propTitulo = t.toString();
                if (propTitulo == null) propTitulo = prop.toString();

                System.out.println("publicarTrelloServlet: procesando propuesta -> " + propTitulo);

                List<?> colaboraciones = obtenerColaboracionesParaPropuesta(port, propTitulo);
                System.out.println("publicarTrelloServlet: colaboraciones encontradas: " + (colaboraciones == null ? 0 : colaboraciones.size()));

                if (colaboraciones == null) colaboraciones = new ArrayList<>();

                try {
                    System.out.println("publicarTrelloServlet: llamando api.publishSingleProposal para " + propTitulo);
                    api.publishSingleProposal(prop, colaboraciones);
                    System.out.println("publicarTrelloServlet: publishSingleProposal terminada para " + propTitulo);
                } catch (Exception e) {
                    System.out.println("publicarTrelloServlet: excepción al publicar " + propTitulo + " -> " + e.getMessage());
                    e.printStackTrace();
                }
            }

            System.out.println("publicarTrelloServlet: fin del loop de propuestas. Forward a home.jsp con mensaje.");
            request.setAttribute("mensaje", "Propuestas publicadas en Trello (ver logs para detalles).");
            request.getRequestDispatcher("home.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error al publicar en Trello: " + e.getMessage());
            request.getRequestDispatcher("error.jsp").forward(request, response);
        }
    }

    private List<?> obtenerColaboracionesParaPropuesta(Object port, String propTitulo) {
        // Mantengo la misma lógica heurística que ya tenías
        try {
            String propTituloNorm = normalize(propTitulo);
            System.out.println("publicarTrelloServlet: obtenerColaboracionesParaPropuesta propTituloNorm=" + propTituloNorm);

            try {
                Method mDto = port.getClass().getMethod("listarColaboracionesDTO");
                Object res = mDto.invoke(port);
                if (res instanceof List) {
                    List<?> allCols = (List<?>) res;
                    List<Object> matches = filtrarColaboracionesPorTitulo(allCols, propTituloNorm);
                    if (!matches.isEmpty()) return matches;
                }
            } catch (NoSuchMethodException nsme) {}

            try {
                Method mEnt = port.getClass().getMethod("listarColaboraciones");
                Object res = mEnt.invoke(port);
                if (res instanceof List) {
                    List<?> allCols = (List<?>) res;
                    List<Object> matches = filtrarColaboracionesPorTitulo(allCols, propTituloNorm);
                    if (!matches.isEmpty()) return matches;
                }
            } catch (NoSuchMethodException nsme) {}

            // heurísticos
            for (Method m : port.getClass().getMethods()) {
                String name = m.getName().toLowerCase();
                if (!name.contains("colab") && !name.contains("colabor")) continue;
                try {
                    Object res = null;
                    if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == String.class) {
                        res = m.invoke(port, propTitulo);
                    } else if (m.getParameterCount() == 0 && List.class.isAssignableFrom(m.getReturnType())) {
                        res = m.invoke(port);
                    }
                    if (res instanceof List) {
                        List<Object> matches = filtrarColaboracionesPorTitulo((List<?>) res, propTituloNorm);
                        if (!matches.isEmpty()) return matches;
                    }
                } catch (Exception e) {
                    // ignorar fallo
                }
            }

            return new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private List<Object> filtrarColaboracionesPorTitulo(List<?> lista, String propTituloNorm) {
        List<Object> matches = new ArrayList<>();
        if (lista == null) return matches;
        for (Object c : lista) {
            try {
                Object pt = tryGetValue(c,
                        "propuestaTitulo",
                        "getPropuestaTitulo",
                        "getPropuesta_titulo",
                        "tituloPropuesta",
                        "getTituloPropuesta",
                        "getPropuesta"
                );
                if (pt != null && normalize(pt.toString()).equalsIgnoreCase(propTituloNorm)) {
                    matches.add(c);
                }
            } catch (Exception e) {}
        }
        return matches;
    }

    private Object tryGetValue(Object obj, String... candidateNames) {
        if (obj == null) return null;
        Class<?> cls = obj.getClass();
        for (String name : candidateNames) {
            if (name == null) continue;
            try {
                Method m = cls.getMethod(name);
                Object v = m.invoke(obj);
                if (v != null) return v;
            } catch (Exception e) {}
            try {
                String cap = Character.toUpperCase(name.charAt(0)) + name.substring(1);
                String[] attempts = new String[] {"get" + cap, "is" + cap};
                for (String a : attempts) {
                    try {
                        Method gm = cls.getMethod(a);
                        Object v = gm.invoke(obj);
                        if (v != null) return v;
                    } catch (Exception ex) {}
                }
            } catch (Exception e) {}
        }
        return null;
    }

    private String normalize(String s) {
        if (s == null) return null;
        String lower = s.toLowerCase().trim();
        String[][] map = {
            {"á","a"},{"à","a"},{"ä","a"},{"â","a"},
            {"é","e"},{"è","e"},{"ë","e"},{"ê","e"},
            {"í","i"},{"ì","i"},{"ï","i"},{"î","i"},
            {"ó","o"},{"ò","o"},{"ö","o"},{"ô","o"},
            {"ú","u"},{"ù","u"},{"ü","u"},{"û","u"},
            {"ñ","n"}
        };
        for (String[] p : map) lower = lower.replace(p[0], p[1]);
        lower = lower.replaceAll("[^\\p{Alnum}\\s]", "").replaceAll("\\s+", " ").trim();
        return lower;
    }
}
