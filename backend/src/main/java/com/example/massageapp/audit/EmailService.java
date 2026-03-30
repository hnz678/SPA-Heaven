package com.example.massageapp.audit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;
    private final EmailNotificationRepository emailNotificationRepository;
    private final String bossEmail;

    public EmailService(JavaMailSender mailSender,
                        EmailNotificationRepository emailNotificationRepository,
                        @Value("${app.boss-email}") String bossEmail) {
        this.mailSender = mailSender;
        this.emailNotificationRepository = emailNotificationRepository;
        this.bossEmail = bossEmail;
    }

    public void sendBossNotification(String subject, String body) {
        EmailNotification notification = new EmailNotification();
        notification.setRecipient(bossEmail);
        notification.setSubject(subject);
        notification.setBody(body);
        notification.setStatus("QUEUED");
        emailNotificationRepository.save(notification);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(bossEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            notification.setStatus("SENT");
        } catch (Exception ex) {
            notification.setStatus("MOCKED");
        }
        emailNotificationRepository.save(notification);
    }
}
