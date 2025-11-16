package servlets;

import clienteWS.IctrlServicio;
import clienteWS.IctrlServicioService;
import clienteWS.MessagingException_Exception;
import clienteWS.PropuestaDTO;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.sun.xml.ws.client.ClientTransportException;
import javax.xml.ws.WebServiceException;
import javax.xml.ws.soap.SOAPFaultException;

/**
 *
 * @author Juanpi
 */
@WebServlet(name = "registrarPagoServlet", urlPatterns = {"/registrarPagoServlet"})
public class registrarPagoServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(registrarPagoServlet.class.getName());

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Mantengo el content type por si necesitás usar processRequest en GET
        response.setContentType("text/html;charset=UTF-8");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
        // Podrías redirigir o mostrar una página si acceden por GET
        response.sendRedirect("index.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);

        // Asegurar codificación antes de leer parámetros
        request.setCharacterEncoding("UTF-8");

        int idColab = -1;
        float monto = 0f;
        String titulo = null;
        String metodo = null;
        String detalle = "";
        String titular = null;

        // Validación de parámetros de entrada
        try {
            idColab = Integer.parseInt(request.getParameter("idColaboracion"));
        } catch (NumberFormatException nfe) {
            LOGGER.log(Level.SEVERE, "idColaboracion inválido: {0}", request.getParameter("idColaboracion"));
            response.sendRedirect("pagarColaboracionServlet?mensaje=error_parametros");
            return;
        }

        try {
            monto = Float.parseFloat(request.getParameter("monto"));
        } catch (NumberFormatException nfe) {
            LOGGER.log(Level.SEVERE, "monto inválido: {0}", request.getParameter("monto"));
            response.sendRedirect("pagarColaboracionServlet?mensaje=error_parametros");
            return;
        }

        titulo = request.getParameter("titulo");
        metodo = request.getParameter("metodo");
        titular = request.getParameter("titular");

        if (metodo != null) {
            switch (metodo) {
                case "Tarjeta":
                    detalle = "Tipo: " + request.getParameter("tipoTarjeta")
                            + ", Num: " + request.getParameter("numero")
                            + ", Vto: " + request.getParameter("vencimiento");
                    break;
                case "Transferencia":
                    detalle = "Banco: " + request.getParameter("banco")
                            + ", Cuenta: " + request.getParameter("cuenta");
                    break;
                case "PayPal":
                    detalle = "Cuenta: " + request.getParameter("cuentaPayPal");
                    break;
                default:
                    detalle = request.getParameter("detalle") == null ? "" : request.getParameter("detalle");
            }
        }

        // Inicializo el cliente WS
        IctrlServicioService service = new IctrlServicioService();
        IctrlServicio port = service.getIctrlServicioPort();

        try {
            // 1) Registrar pago - si esto falla, salta al catch y NO continuo con mails
            port.registrarPago(idColab, monto, metodo, detalle, titular);

            // 2) Traemos la colaboración desde el WS
            clienteWS.ColaboracionDTO colab = port.obtenerColaboracion(idColab);
            if (colab == null) {
                LOGGER.log(Level.SEVERE, "Colaboracion no encontrada para id {0}", idColab);
                response.sendRedirect("pagarColaboracionServlet?mensaje=error_no_colab");
                return;
            }

            // 3) Traemos propuesta y colaborador asociados
            PropuestaDTO p = port.buscoPropuestaDTO(colab.getPropuestaTitulo());
            clienteWS.ColaboradorDTO c = port.buscoColaboradorDTO(colab.getColaboradorNickname());

            // 4) Correos desde UsuarioDTO
            clienteWS.UsuarioDTO uProp = port.buscoUsuarioDTO(p.getProponenteNickname());
            clienteWS.UsuarioDTO uCol = port.buscoUsuarioDTO(c.getNickname());

            String correoProp = (uProp != null) ? uProp.getCorreo() : null;
            String correoCol = (uCol != null) ? uCol.getCorreo() : null;

            // 5) Fecha
            String fechaPago = new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm").format(new java.util.Date());

            String asunto = "[Culturarte] [" + fechaPago + "] Pago de colaboración registrado";

            // ==========================
            //      EMAIL PROPONENTE
            // ==========================
            String htmlProp = port.generarHTMLPago(p, c, fechaPago, false);
            try {
                if (correoProp != null && !correoProp.isEmpty()) {
                    port.enviarCorreoHTML(correoProp, asunto, htmlProp);
                } else {
                    LOGGER.log(Level.WARNING, "No se encontró correo del proponente para propuesta {0}", p.getTitulo());
                }
            } catch (MessagingException_Exception mex) {
                // Logueo el error de envío pero no detengo el flujo principal
                LOGGER.log(Level.SEVERE, "Error enviando email al proponente: {0}", mex.getMessage());
                LOGGER.log(Level.FINE, "Traza: ", mex);
            }

            // ==========================
            //      EMAIL COLABORADOR
            // ==========================
            String htmlCol = port.generarHTMLPago(p, c, fechaPago, true);
            try {
                if (correoCol != null && !correoCol.isEmpty()) {
                    port.enviarCorreoHTML(correoCol, asunto, htmlCol);
                } else {
                    LOGGER.log(Level.WARNING, "No se encontró correo del colaborador: {0}", c.getNickname());
                }
            } catch (MessagingException_Exception mex) {
                LOGGER.log(Level.SEVERE, "Error enviando email al colaborador: {0}", mex.getMessage());
                LOGGER.log(Level.FINE, "Traza: ", mex);
            }

            // Todo ok
            response.sendRedirect("pagarColaboracionServlet?mensaje=ok");

        } catch (ClientTransportException cte) {
            // Este es el caso donde el servidor remoto devolvió HTTP 500, timeout, etc.
            LOGGER.log(Level.SEVERE, "ClientTransportException al llamar al servicio WS: {0}", cte.getMessage());
            LOGGER.log(Level.FINE, "Traza: ", cte);
            // Si el cause tiene más info, la logueo
            if (cte.getCause() != null) {
                LOGGER.log(Level.SEVERE, "Cause: {0}", cte.getCause().toString());
            }
            // Redirijo a página de pago con flag de error para que la UI muestre algo amigable
            response.sendRedirect("pagarColaboracionServlet?mensaje=error_ws");
        } catch (SOAPFaultException sfe) {
            // Captura de faults SOAP (mensaje de fault disponible)
            LOGGER.log(Level.SEVERE, "SOAPFaultException: {0}", sfe.getFault().getFaultString());
            LOGGER.log(Level.FINE, "Traza: ", sfe);
            response.sendRedirect("pagarColaboracionServlet?mensaje=error_soapfault");
        } catch (WebServiceException wse) {
            // Errores generales de WebService (conexión, binding, etc.)
            LOGGER.log(Level.SEVERE, "WebServiceException al invocar WS: {0}", wse.getMessage());
            LOGGER.log(Level.FINE, "Traza: ", wse);
            response.sendRedirect("pagarColaboracionServlet?mensaje=error_ws");
        } catch (Exception ex) {
            // Cualquier otra excepción inesperada
            LOGGER.log(Level.SEVERE, "Error inesperado en registrarPagoServlet: {0}", ex.toString());
            LOGGER.log(Level.FINE, "Traza: ", ex);
            response.sendRedirect("pagarColaboracionServlet?mensaje=error_general");
        }
    }

    @Override
    public String getServletInfo() {
        return "Servlet para registrar pagos y notificar por email";
    }
}
