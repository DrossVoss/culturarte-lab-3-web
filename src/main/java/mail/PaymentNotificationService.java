package mail;

import mail.MailService;
import mail.TemplateRenderer;

import javax.transaction.TransactionSynchronizationRegistry;
import javax.annotation.Resource;
import jakarta.mail.MessagingException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentNotificationService {

    private final MailService mailService;
    @Resource
    private TransactionSynchronizationRegistry txRegistry; // el contenedor debe proveerlo

    public PaymentNotificationService(MailService mailService) {
        this.mailService = mailService;
    }

    /**
     * Llama a este método justo después de persistir la entidad Payment dentro de la transacción.
     * Se registrará un callback para ejecutarse AFTER_COMPLETION y solo enviará email si la tx committed.
     */
    public void scheduleNotificationAfterCommit(
            String recipientEmail,
            String recipientRole,
            String proposalTitle,
            String proponentName,
            String collaboratorName,
            BigDecimal amount,
            LocalDateTime paymentDate,
            boolean isCollaborator,
            String receiptLink
    ) {
        // Crea un runnable con los parámetros que ejecutará después del commit
        Runnable task = () -> {
            String subject = String.format("[Culturarte] [%s] Pago de colaboración registrado",
                    paymentDate.format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));
            String html = TemplateRenderer.renderPaymentNotification(
                    recipientRole, proposalTitle, proponentName, collaboratorName, amount, paymentDate, isCollaborator, receiptLink
            );
            try {
                mailService.sendHtml(recipientEmail, subject, html);
                // opcional: marcar en BD que notificación enviada (si quieres)
            } catch (MessagingException e) {
                // log y/o programar reintento: aquí solo se captura la excepción
                e.printStackTrace();
            }
        };

        // Registramos una synchronización que se ejecuta cuando la tx finaliza
        Object txKey = txRegistry.getTransactionKey();
        txRegistry.registerInterposedSynchronization(new javax.transaction.Synchronization() {
            @Override
            public void beforeCompletion() { /* no-op */ }

            @Override
            public void afterCompletion(int status) {
                // Status: Status.STATUS_COMMITTED == 0? (contornos varían). Usamos javax.transaction.Status
                if (status == javax.transaction.Status.STATUS_COMMITTED) {
                    // ejecutar en hilo separado para no bloquear el hilo tx (opcional)
                    new Thread(task, "mail-sender").start();
                } else {
                    // transacción hizo rollback: NO enviar
                }
            }
        });
    }
}
