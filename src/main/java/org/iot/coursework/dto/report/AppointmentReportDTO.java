package org.iot.coursework.dto.report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentReportDTO {
    private String reportType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long totalAppointments;
    private Map<String, Long> appointmentsByStatus;
    private Map<String, Long> appointmentsByDoctor;
    private Map<LocalDate, Long> appointmentsByDate;
}

