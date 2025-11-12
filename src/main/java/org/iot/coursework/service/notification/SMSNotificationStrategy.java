package org.iot.coursework.service.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Concrete Strategy: SMS notification implementation
 */
@Slf4j
@Component("smsNotification")
public class SMSNotificationStrategy implements NotificationStrategy {
    
    @Override
    public boolean send(String recipient, String subject, String message) {
        try {
            // TODO: Integrate with actual SMS service (Twilio, AWS SNS, etc.)
            log.info("Sending SMS to: {}", recipient);
            log.info("Message: {}", message);
            
            // Simulate sending
            Thread.sleep(100);
            
            log.info("SMS sent successfully to: {}", recipient);
            return true;
        } catch (Exception e) {
            log.error("Failed to send SMS to: {}", recipient, e);
            return false;
        }
    }
    
    @Override
    public String getType() {
        return "SMS";
    }
}

