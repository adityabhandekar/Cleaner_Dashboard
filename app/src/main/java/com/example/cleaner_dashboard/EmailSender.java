package com.example.cleaner_dashboard;

import android.os.AsyncTask;
import android.util.Log;

import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class EmailSender extends AsyncTask<Void, Void, Boolean> {

    private static final String TAG = "EmailSender";

    private String recipientEmail;
    private String subject;
    private String message;
    private EmailCallback callback;

    public interface EmailCallback {
        void onEmailSent(boolean success);
    }

    public EmailSender(String recipientEmail, String subject, String message, EmailCallback callback) {
        this.recipientEmail = recipientEmail;
        this.subject = subject;
        this.message = message;
        this.callback = callback;
    }

    @Override
    protected Boolean doInBackground(Void... voids) {
        try {
            Properties properties = new Properties();
            properties.put("mail.smtp.host", EmailConfig.SMTP_HOST);
            properties.put("mail.smtp.port", EmailConfig.SMTP_PORT);
            properties.put("mail.smtp.auth", "true");
            properties.put("mail.smtp.starttls.enable", String.valueOf(EmailConfig.ENABLE_TLS));

            Session session = Session.getInstance(properties, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(EmailConfig.SENDER_EMAIL, EmailConfig.SENDER_PASSWORD);
                }
            });

            MimeMessage mimeMessage = new MimeMessage(session);
            mimeMessage.setFrom(new InternetAddress(EmailConfig.SENDER_EMAIL));
            mimeMessage.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            mimeMessage.setSubject(subject);
            mimeMessage.setText(message);

            Transport.send(mimeMessage);
            return true;

        } catch (MessagingException e) {
            Log.e(TAG, "Email sending failed: " + e.getMessage());
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected void onPostExecute(Boolean success) {
        if (callback != null) {
            callback.onEmailSent(success);
        }
    }
}
