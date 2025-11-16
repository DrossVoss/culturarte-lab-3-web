package mail;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Date;
import java.util.Properties;

public class MailService {
    private final Session session;
    private final String from;

    public MailService(String host, int port, String username, String password, boolean auth, boolean starttls, String from) {
        this.from = from;
        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", String.valueOf(auth));
        props.put("mail.smtp.starttls.enable", String.valueOf(starttls));
        props.put("mail.mime.charset", "UTF-8");

        if (auth && username != null && !username.isBlank()) {
            Authenticator a = new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            };
            this.session = Session.getInstance(props, a);
        } else {
            this.session = Session.getInstance(props);
        }

        // Opcional: session.setDebug(true);
    }

    public void sendHtml(String to, String subject, String htmlBody) throws MessagingException {
        MimeMessage msg = new MimeMessage(session);
        msg.setFrom(new InternetAddress(from));
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
        msg.setSubject(subject, "UTF-8");
        msg.setSentDate(new Date());

        // Soporte para multipart (por si quieres adjuntos después)
        MimeBodyPart htmlPart = new MimeBodyPart();
        htmlPart.setContent(htmlBody, "text/html; charset=UTF-8");

        MimeMultipart mp = new MimeMultipart("alternative");
        mp.addBodyPart(htmlPart);
        msg.setContent(mp);

        Transport.send(msg);
    }
}
