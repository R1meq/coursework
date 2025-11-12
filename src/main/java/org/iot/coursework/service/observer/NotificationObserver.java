package org.iot.coursework.service.observer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.iot.coursework.entity.Appointment;
import org.iot.coursework.entity.Notification;
import org.iot.coursework.entity.enums.NotificationStatus;
import org.iot.coursework.entity.enums.NotificationType;
import org.iot.coursework.repository.AppointmentRepository;
import org.iot.coursework.service.notification.NotificationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

/**
 * Concrete Observer: Sends notifications when appointments change
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationObserver implements AppointmentObserver {
    
    private final NotificationContext notificationContext;
    private final AppointmentRepository appointmentRepository;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    
    @Override
    @Async
    public void onAppointmentCreated(Appointment appointment) {
        log.info("NotificationObserver.onAppointmentCreated() CALLED");
        log.info("   Appointment ID: {}", appointment.getId());
        log.info("   Thread: {}", Thread.currentThread().getName());
        
        try {
            // Reload appointment with relationships in async transaction context to avoid detached entity issues
            log.info("Reloading appointment with relationships...");
            Appointment managedAppointment = appointmentRepository.findByIdWithRelations(appointment.getId());
            if (managedAppointment == null) {
                log.error("Appointment {} not found for notification", appointment.getId());
                return;
            }
            log.info("Appointment reloaded successfully");
        
            // Send email notification to patient
            log.info("Sending email notification...");
            sendEmailNotification(managedAppointment, "Appointment Confirmed",
                    String.format("Your appointment with Dr. %s %s is confirmed for %s",
                            managedAppointment.getDoctor().getFirstName(),
                            managedAppointment.getDoctor().getLastName(),
                            managedAppointment.getAppointmentDateTime().format(formatter)));
            
            // Send SMS notification to patient
            log.info("Sending SMS notification...");
            sendSMSNotification(managedAppointment,
                    String.format("Appointment confirmed with Dr. %s on %s",
                            managedAppointment.getDoctor().getLastName(),
                            managedAppointment.getAppointmentDateTime().format(formatter)));
            
            log.info("NotificationObserver.onAppointmentCreated() COMPLETED");
        } catch (Exception e) {
            log.error("ERROR in NotificationObserver.onAppointmentCreated(): {}", e.getMessage(), e);
            throw e; // Re-throw to see in logs
        }
    }
    
    @Override
    @Async
    public void onAppointmentCancelled(Appointment appointment) {
        log.info("Observer: Appointment cancelled, sending notifications...");
        
        // Reload appointment with relationships in async transaction context to avoid detached entity issues
        Appointment managedAppointment = appointmentRepository.findByIdWithRelations(appointment.getId());
        if (managedAppointment == null) {
            log.error("Appointment {} not found for notification", appointment.getId());
            return;
        }
        
        sendEmailNotification(managedAppointment, "Appointment Cancelled",
                String.format("Your appointment on %s has been cancelled. Reason: %s",
                        managedAppointment.getAppointmentDateTime().format(formatter),
                        managedAppointment.getCancellationReason()));
    }
    
    @Override
    @Async
    public void onAppointmentConfirmed(Appointment appointment) {
        log.info("Observer: Appointment confirmed by doctor, sending notification...");
        
        // Reload appointment with relationships in async transaction context to avoid detached entity issues
        Appointment managedAppointment = appointmentRepository.findByIdWithRelations(appointment.getId());
        if (managedAppointment == null) {
            log.error("Appointment {} not found for notification", appointment.getId());
            return;
        }
        
        sendEmailNotification(managedAppointment, "Appointment Confirmed by Doctor",
                String.format("Dr. %s has confirmed your appointment on %s",
                        managedAppointment.getDoctor().getLastName(),
                        managedAppointment.getAppointmentDateTime().format(formatter)));
    }
    
    private void sendEmailNotification(Appointment appointment, String subject, String message) {
        try {
            Notification notification = new Notification();
            notification.setAppointment(appointment);
            notification.setType(NotificationType.EMAIL);
            notification.setRecipientContact(appointment.getPatient().getEmail());
            notification.setMessage(message);
            notification.setStatus(NotificationStatus.PENDING);
            
            notificationContext.sendNotification(notification);
        } catch (Exception e) {
            log.error("Failed to send email notification for appointment {}", appointment.getId(), e);
        }
    }
    
    private void sendSMSNotification(Appointment appointment, String message) {
        try {
            Notification notification = new Notification();
            notification.setAppointment(appointment);
            notification.setType(NotificationType.SMS);
            notification.setRecipientContact(appointment.getPatient().getPhoneNumber());
            notification.setMessage(message);
            notification.setStatus(NotificationStatus.PENDING);
            
            notificationContext.sendNotification(notification);
        } catch (Exception e) {
            log.error("Failed to send SMS notification for appointment {}", appointment.getId(), e);
        }
    }
}

