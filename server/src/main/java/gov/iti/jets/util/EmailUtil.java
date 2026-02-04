package gov.iti.jets.util;


import gov.iti.jets.dto.InvitationDto;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class EmailUtil {
    private static final String MY_EMAIL = "sarahsameh7@gmail.com";
    private static final String APP_PASSWORD = "hile dsco entw pvol";
    public static void sendInvitationEmail(InvitationDto dto){
        String senderName = dto.getSenderName();
        String receiverName = dto.getReceiverName();
        String receiverEmail = dto.getRecipentEmail();

        new Thread(() -> {

            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");
            props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(MY_EMAIL, APP_PASSWORD); }
            });

            try {

                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(MY_EMAIL));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(receiverEmail));
                message.setSubject("JConnect Invitation from " + senderName);

                String content = "Hello!\n\n" + senderName +
                        " has invited you to connect on JConnect Chat App.\n" +
                        "Log in now to accept the invitation!";

                message.setText(content);

                Transport.send(message);
                System.out.println("Successfully sent email to: " + receiverName);

            } catch (MessagingException e) {
                System.err.println("Failed to send email. Check your App Password or Internet.");
                e.printStackTrace();
            }
        }).start();

}
}

