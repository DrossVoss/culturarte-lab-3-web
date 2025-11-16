package servlets;

import mail.MailService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet(name="TestMailServlet", urlPatterns = {"/testMail"})
public class TestMailServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String smtpHost = System.getenv().getOrDefault("SMTP_HOST", "localhost");
        int smtpPort = Integer.parseInt(System.getenv().getOrDefault("SMTP_PORT", "1025"));
        String mailFrom = System.getenv().getOrDefault("MAIL_FROM", "no-reply@culturarte.example");

        MailService mailService = new MailService(smtpHost, smtpPort, null, null, false, false, mailFrom);
        try {
            mailService.sendHtml("destino@example.test", "[TEST] correo de prueba", "<html><body><h1>Prueba</h1><p>Si ves esto, SMTP funciona</p></body></html>");
            resp.getWriter().println("Mail enviado (revisá MailHog).");
        } catch (Exception e) {
            resp.getWriter().println("Error enviando mail: " + e.getMessage());
            e.printStackTrace(resp.getWriter());
        }
    }
}
