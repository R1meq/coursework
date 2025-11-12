package org.iot.coursework.service.notification;

/**
 * Strategy Pattern: Interface for different notification strategies
 * Allows switching between Email, SMS, or other notification types
 */
public interface NotificationStrategy {
    
    /**
     * Send notification to recipient
     * @param recipient Email or phone number
     * @param subject Subject/title of notification
     * @param message Message content
     * @return true if sent successfully
     */
    boolean send(String recipient, String subject, String message);
    
    /**
     * Get the type of this notification strategy
     */
    String getType();
}

