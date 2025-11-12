package org.iot.coursework.service.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Concrete Strategy: Email notification implementation
 */
@Slf4j
@Component("emailNotification")
public class EmailNotificationStrategy implements NotificationStrategy {
    
    @Override
    public boolean send(String recipient, String subject, String message) {
        try {
            // TODO: Integrate with actual email service (SMTP, SendGrid, etc.)
            log.info("Sending EMAIL to: {}", recipient);
            log.info("Subject: {}", subject);
            log.info("Message: {}", message);
            
            // Simulate sending
            Thread.sleep(100);
            
            log.info("Email sent successfully to: {}", recipient);
            return true;
        } catch (Exception e) {
            log.error("Failed to send email to: {}", recipient, e);
            return false;
        }
    }
    
    @Override
    public String getType() {
        return "EMAIL";
    }
}

