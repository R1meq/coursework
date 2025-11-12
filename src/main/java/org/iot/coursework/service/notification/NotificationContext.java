package org.iot.coursework.service.notification;

import lombok.extern.slf4j.Slf4j;
import org.iot.coursework.entity.Notification;
import org.iot.coursework.entity.enums.NotificationStatus;
import org.iot.coursework.entity.enums.NotificationType;
import org.iot.coursework.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Context class for Strategy Pattern
 * Selects and executes appropriate notification strategy
 */
@Slf4j
@Service
public class NotificationContext {
    
    private final Map<NotificationType, NotificationStrategy> strategies = new HashMap<>();
    private final NotificationRepository notificationRepository;
    
    public NotificationContext(
            @Qualifier("emailNotification") NotificationStrategy emailStrategy,
            @Qualifier("smsNotification") NotificationStrategy smsStrategy,
            NotificationRepository notificationRepository) {
        
        this.strategies.put(NotificationType.EMAIL, emailStrategy);
        this.strategies.put(NotificationType.SMS, smsStrategy);
        this.notificationRepository = notificationRepository;
    }
    
    /**
     * Send notification using appropriate strategy and save to database
     * Uses REQUIRES_NEW propagation to ensure transaction isolation when called from async methods
     */
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public boolean sendNotification(Notification notification) {
        try {
            NotificationStrategy strategy = strategies.get(notification.getType());
            
            if (strategy == null) {
                log.error("No strategy found for notification type: {}", notification.getType());
                notification.setStatus(NotificationStatus.FAILED);
                notificationRepository.save(notification);
                return false;
            }
            
            log.info("Sending {} notification to: {}", 
                    notification.getType(), notification.getRecipientContact());
            
            boolean success = strategy.send(
                    notification.getRecipientContact(),
                    "Appointment Reminder",
                    notification.getMessage()
            );
            
            if (success) {
                notification.setStatus(NotificationStatus.SENT);
                notification.setSentAt(LocalDateTime.now());
            } else {
                notification.setStatus(NotificationStatus.FAILED);
            }
            
            notificationRepository.save(notification);
            return success;
        } catch (Exception e) {
            log.error("Error sending notification: {}", e.getMessage(), e);
            try {
                notification.setStatus(NotificationStatus.FAILED);
                notificationRepository.save(notification);
            } catch (Exception saveException) {
                log.error("Failed to save notification with FAILED status", saveException);
            }
            return false;
        }
    }
}

