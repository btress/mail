package com.mailserver.server;

import java.util.List;
import java.util.Properties;

import com.mailserver.SMTPConfig;
import com.mailserver.dao.AttachmentDAO;
import com.mailserver.model.Attachment;

import jakarta.activation.DataHandler;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;

final class GmailRelay {
    private GmailRelay() {
    }

    static boolean isGmailRecipient(String address) {
        return address != null && address.trim().toLowerCase(java.util.Locale.ROOT).endsWith("@gmail.com");
    }

    static boolean isConfigured() {
        return SMTPConfig.isConfigured();
    }

    static void send(String originalSender, String recipient, String subject, String body,
                     List<Attachment> attachments, AttachmentDAO attachmentDAO) throws MessagingException {
        String account = SMTPConfig.USERNAME;
        String password = SMTPConfig.APP_PASSWORD;
        if (account.isBlank() || password.isBlank()) {
            throw new MessagingException("Gmail SMTP credentials are missing");
        }

        Properties properties = new Properties();
        properties.put("mail.smtp.host", SMTPConfig.HOST);
        properties.put("mail.smtp.port", Integer.toString(SMTPConfig.PORT));
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.starttls.required", "true");
        properties.put("mail.smtp.ssl.checkserveridentity", "true");
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "20000");
        properties.put("mail.smtp.writetimeout", "20000");

        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(account, password);
            }
        });
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(account));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient, true));
        if (originalSender != null && !originalSender.isBlank()) {
            message.setReplyTo(InternetAddress.parse(originalSender, true));
        }
        message.setSubject(subject, "UTF-8");

        if (attachments.isEmpty()) {
            message.setText(body, "UTF-8");
        } else {
            MimeMultipart multipart = new MimeMultipart();
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(body, "UTF-8");
            multipart.addBodyPart(textPart);
            for (Attachment metadata : attachments) {
                Attachment attachment = attachmentDAO.getAttachmentData(metadata.getId());
                if (attachment == null || attachment.getFileData() == null) {
                    throw new MessagingException("Attachment unavailable: " + metadata.getId());
                }
                MimeBodyPart part = new MimeBodyPart();
                part.setDataHandler(new DataHandler(new ByteArrayDataSource(
                        attachment.getFileData(), attachment.getContentType())));
                part.setFileName(attachment.getFilename());
                multipart.addBodyPart(part);
            }
            message.setContent(multipart);
        }
        Transport.send(message);
    }

}
