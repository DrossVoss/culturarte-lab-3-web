package servlets;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import clienteWS.IctrlServicio;
import clienteWS.IctrlServicioService;
import clienteWS.Proponente;

@WebServlet(name = "BajaProponenteServlet", urlPatterns = {"/bajaProponente"})
public class BajaProponenteServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Mostrar confirmación (siempre vía GET)
        request.getRequestDispatcher("confirmarBaja.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            // No hay sesión: pedir login
            response.sendRedirect("inicioSesion.jsp");
            return;
        }

        // Nombre de atributo que usás en login.jsp / LoginServlet
        String nicknameSesion = (String) sesion.getAttribute("usuarioLogueado");
        String rol = (String) sesion.getAttribute("rol");

        if (nicknameSesion == null || nicknameSesion.isEmpty()) {
            response.sendRedirect("inicioSesion.jsp");
            return;
        }

        if (rol == null || !rol.equalsIgnoreCase("proponente")) {
            // Usuario no autorizado para esta acción
            // Evitamos forward a JSP inexistente — mostramos error simple
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<html><head><meta charset='utf-8'><title>Error</title></head><body>");
                out.println("<h2>Acceso denegado</h2>");
                out.println("<p>Solo un usuario con rol <strong>proponente</strong> puede eliminar su cuenta.</p>");
                out.println("<p><a href='index.jsp'>Volver al inicio</a></p>");
                out.println("</body></html>");
            }
            return;
        }

        // leer persistir: puede venir "true"/"false" o checkbox "on"
        String persistParam = request.getParameter("persistir");
        boolean persistir = false;
        if (persistParam != null) {
            persistir = "true".equalsIgnoreCase(persistParam) || "on".equalsIgnoreCase(persistParam);
        }

        try {
            // Llamada al WebService
            IctrlServicioService service = new IctrlServicioService();
            IctrlServicio port = service.getIctrlServicioPort();

            // Ejecutar la baja
            port.bajaProponente(nicknameSesion, persistir);

            // Verificar que se eliminó: invocar buscoProponente() — si devuelve null, OK.
            Proponente check = port.buscoProponente(nicknameSesion);

            if (check == null) {
                // Eliminación verificada
                sesion.invalidate();

                // forward a la página de éxito si existe
                // (si no existe, se mostrará igualmente una pequeña página de éxito)
                try {
                    request.setAttribute("mensaje", "Tu cuenta fue procesada. Ver detalles abajo.");
                    request.getRequestDispatcher("bajaExitosa.jsp").forward(request, response);
                    return;
                } catch (Exception ex) {
                    // Si bajaExitosa.jsp no existe, mostramos un HTML básico
                    response.setContentType("text/html;charset=UTF-8");
                    try (PrintWriter out = response.getWriter()) {
                        out.println("<html><head><meta charset='utf-8'><title>Baja realizada</title></head><body>");
                        out.println("<h2>Cuenta eliminada</h2>");
                        out.println("<p>Tu cuenta fue procesada. Ver detalles abajo.</p>");
                        out.println("<p><a href='index.jsp'>Volver al inicio</a></p>");
                        out.println("</body></html>");
                    }
                    return;
                }
            } else {
                // No se eliminó: informar y dejar el link a confirmarBaja para reintento
                // También sugerimos revisar logs del servidor y permisos del FS si persistir=true
                response.setContentType("text/html;charset=UTF-8");
                try (PrintWriter out = response.getWriter()) {
                    out.println("<html><head><meta charset='utf-8'><title>Error al eliminar</title></head><body>");
                    out.println("<h2>No se pudo eliminar la cuenta</h2>");
                    out.println("<p>El servidor respondió pero la cuenta sigue existiendo.</p>");
                    out.println("<p>Posibles causas: errores en la persistencia (constraint/fk), transacciones revertidas, o el servicio WS no ejecutó correctamente la eliminación.</p>");
                    out.println("<ul>");
                    out.println("<li>Si seleccionaste guardar copia (persistir=true), revisá que el servidor tenga permisos de escritura en la carpeta <code>backups_proponentes</code>.</li>");
                    out.println("<li>Revisá los logs del servidor donde corre el WS para ver excepciones.</li>");
                    out.println("</ul>");
                    out.println("<p><a href='confirmarBaja.jsp'>Intentar de nuevo</a> — <a href='index.jsp'>Volver</a></p>");
                    out.println("</body></html>");
                }
                return;
            }

        } catch (Exception e) {
            // Error en la invocación WS o en tiempo de ejecución: mostrar información minimamente útil
            e.printStackTrace();
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<html><head><meta charset='utf-8'><title>Error</title></head><body>");
                out.println("<h2>Error al procesar la eliminación</h2>");
                out.println("<p>Detalle: " + (e.getMessage() != null ? e.getMessage() : "excepción desconocida") + "</p>");
                out.println("<p>Mirar logs del servidor para más detalles.</p>");
                out.println("<p><a href='confirmarBaja.jsp'>Volver</a></p>");
                out.println("</body></html>");
            }
        }
    }
}
