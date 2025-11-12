package org.iot.coursework.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.iot.coursework.service.AppointmentService;
import org.iot.coursework.service.observer.AppointmentObserver;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration to register observers with the subject (AppointmentService)
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class ObserverConfig {
    
    private final AppointmentService appointmentService;
    private final AppointmentObserver notificationObserver;
    
    @PostConstruct
    public void registerObservers() {
        log.info("Registering observers...");
        log.info("   Observer type: {}", notificationObserver.getClass().getSimpleName());
        appointmentService.registerObserver(notificationObserver);
        log.info("Observer registered successfully");
    }
}

