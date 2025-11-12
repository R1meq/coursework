package org.iot.coursework.service.observer;

import org.iot.coursework.entity.Appointment;

/**
 * Observer Pattern: Interface for observers watching appointment events
 */
public interface AppointmentObserver {
    
    /**
     * Called when a new appointment is created
     */
    void onAppointmentCreated(Appointment appointment);
    
    /**
     * Called when an appointment is cancelled
     */
    void onAppointmentCancelled(Appointment appointment);
    
    /**
     * Called when an appointment is confirmed
     */
    void onAppointmentConfirmed(Appointment appointment);
}

