package servlets;

import clienteWS.ColaboracionDTO;
import clienteWS.IctrlServicio;
import clienteWS.IctrlServicioService;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "generarConstanciaServlet", urlPatterns = {"/generarConstanciaServlet"})
public class generarConstanciaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("=== generarConstanciaServlet ===");
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=constancia.pdf");

        int idColab;
        try {
            idColab = Integer.parseInt(request.getParameter("id"));
            System.out.println("→ ID recibido: " + idColab);
        } catch (Exception e) {
            System.out.println("❌ ID inválido: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID inválido.");
            return;
        }

        IctrlServicioService service = new IctrlServicioService();
        IctrlServicio port = service.getIctrlServicioPort();

        List<ColaboracionDTO> todas = port.listarColaboracionesDTO();
        ColaboracionDTO c = null;
        for (ColaboracionDTO col : todas) {
            if (col.getId() == idColab) {
                c = col;
                break;
            }
        }

        if (c == null) {
            System.out.println("❌ Colaboración no encontrada.");
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Colaboración no encontrada.");
            return;
        }

        if (!c.isPagada()) {
            System.out.println("⚠️ La colaboración no está pagada.");
            response.sendError(HttpServletResponse.SC_CONFLICT, "La colaboración aún no tiene pago registrado.");
            return;
        }

        System.out.println("✅ Generando PDF para colaboración: " + c.getId());

        try (OutputStream out = response.getOutputStream()) {
            Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font tituloFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph titulo = new Paragraph("CONSTANCIA DE PAGO DE COLABORACIÓN", tituloFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            doc.add(titulo);
            doc.add(new Paragraph(" "));

            Font normal = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

            doc.add(new Paragraph("Emitido por Culturarte", normal));
            doc.add(new Paragraph("Fecha de emisión: " + sdf.format(new java.util.Date()), normal));
            doc.add(new Paragraph(" "));

            LineSeparator line = new LineSeparator();
            line.setLineColor(BaseColor.LIGHT_GRAY);
            doc.add(line);
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("📌 Propuesta: " + c.getPropuestaTitulo(), normal));
            doc.add(new Paragraph("👤 Colaborador: " + c.getColaboradorNickname(), normal));
            doc.add(new Paragraph("💰 Monto pagado: $" + c.getMontoAportado(), normal));
            java.util.Date fechaPago = null;
            try {
                if (c.getFecha() != null) {
                    fechaPago = c.getFecha().toGregorianCalendar().getTime();
                }
            } catch (Exception e) {
                System.out.println("⚠️ No se pudo convertir fecha correctamente: " + e.getMessage());
            }

            String fechaTexto = (fechaPago != null) ? sdf.format(fechaPago) : "No disponible";
            doc.add(new Paragraph("📅 Fecha del pago: " + fechaTexto, normal));

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Gracias por preferirnos,", normal));
            doc.add(new Paragraph("El equipo de Culturarte", normal));

            doc.close();
            out.flush();
            System.out.println("✅ PDF generado correctamente.");

        } catch (Exception e) {
            System.out.println("💥 Error generando PDF: " + e.getMessage());
            e.printStackTrace();
            response.reset();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al generar el PDF.");
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().println("Error al crear pdf: " + e.getMessage());
            return;
        }
    }
}
