package mail;

import org.apache.commons.text.StringEscapeUtils;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class TemplateRenderer {

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public static String renderPaymentNotification(
            String recipientRole,       // "Proponente" o "Colaborador"
            String proposalTitle,
            String proponentName,
            String collaboratorName,
            BigDecimal amount,
            LocalDateTime paymentDate,
            boolean isCollaborator,
            String receiptLink // puede ser null
    ) {
        // escapado para evitar inyección de HTML
        String titleEsc = StringEscapeUtils.escapeHtml4(proposalTitle == null ? "" : proposalTitle);
        String proponentEsc = StringEscapeUtils.escapeHtml4(proponentName == null ? "" : proponentName);
        String collaboratorEsc = StringEscapeUtils.escapeHtml4(collaboratorName == null ? "" : collaboratorName);
        String amountEsc = amount == null ? "0" : amount.toString();
        String dateEsc = paymentDate == null ? "" : paymentDate.format(DF);

        StringBuilder sb = new StringBuilder();
        sb.append("<!doctype html><html><head><meta charset='utf-8'/>")
          .append("<style>body{font-family:Arial,Helvetica,sans-serif;color:#333} .details{border-top:1px solid #eee;padding-top:8px}</style>")
          .append("</head><body>");
        sb.append("<p>Estimado/a ").append(StringEscapeUtils.escapeHtml4(recipientRole)).append(". ")
          .append("El pago correspondiente a la colaboración de la propuesta <strong>").append(titleEsc)
          .append("</strong> realizada por <strong>").append(collaboratorEsc)
          .append("</strong> ha sido registrado en forma exitosa.</p>");

        sb.append("<div class='details'><p>---Detalles de la Colaboración</p><ul>")
          .append("<li><strong>Propuesta:</strong> ").append(titleEsc).append("</li>")
          .append("<li><strong>Proponente:</strong> ").append(proponentEsc).append("</li>")
          .append("<li><strong>Colaborador:</strong> ").append(collaboratorEsc).append("</li>")
          .append("<li><strong>Monto:</strong> $ ").append(amountEsc).append("</li>")
          .append("<li><strong>Fecha de pago:</strong> ").append(dateEsc).append("</li>")
          .append("</ul></div>");

        if (isCollaborator && receiptLink != null && !receiptLink.isBlank()) {
            // escapamos la URL por seguridad (aunque en links se acepta normalmente URL sin escapar)
            sb.append("<p>Si es colaborador, <a href='").append(StringEscapeUtils.escapeHtml4(receiptLink))
              .append("'>haga clic aquí para solicitar la constancia de pago</a>.</p>");
        }

        sb.append("<p>Gracias por preferirnos,<br/>Saludos.<br/>Culturarte.</p>");
        sb.append("</body></html>");
        return sb.toString();
    }
}
