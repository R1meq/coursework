package org.iot.coursework.service.report.data;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

/**
 * Processed data for appointment report
 */
@Data
@AllArgsConstructor
public class AppointmentProcessedData {
    private long totalAppointments;
    private Map<String, Long> appointmentsByStatus;
    private Map<String, Long> appointmentsByDoctor;
    private Map<LocalDate, Long> appointmentsByDate;
}

