package org.iot.coursework.service.report;

import lombok.extern.slf4j.Slf4j;
import org.iot.coursework.dto.report.AppointmentReportDTO;
import org.iot.coursework.entity.Appointment;
import org.iot.coursework.repository.AppointmentRepository;
import org.iot.coursework.service.report.data.AppointmentProcessedData;
import org.iot.coursework.service.report.data.AppointmentRawData;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Concrete implementation: Report for appointments per day/month/doctor
 * Fully type-safe data flow: AppointmentRawData -> AppointmentProcessedData -> AppointmentReportDTO
 */
@Slf4j
public class AppointmentReport extends Report<AppointmentRawData, AppointmentProcessedData, AppointmentReportDTO> {
    
    private final AppointmentRepository appointmentRepository;
    
    public AppointmentReport(AppointmentRepository appointmentRepository, 
                            LocalDate startDate, 
                            LocalDate endDate) {
        super(startDate, endDate);
        this.appointmentRepository = appointmentRepository;
    }
    
    @Override
    protected AppointmentRawData fetchData() {
        log.info("Fetching appointments from {} to {}", startDate, endDate);
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        
        List<Appointment> appointments = appointmentRepository.findAll().stream()
                .filter(app -> app.getAppointmentDateTime().isAfter(start) && 
                              app.getAppointmentDateTime().isBefore(end))
                .collect(Collectors.toList());
        
        return new AppointmentRawData(appointments);
    }
    
    @Override
    protected AppointmentProcessedData processData(AppointmentRawData rawData) {
        List<Appointment> appointments = rawData.getAppointments();
        
        Map<String, Long> byStatus = new HashMap<>();
        Map<String, Long> byDoctor = new HashMap<>();
        Map<LocalDate, Long> byDate = new HashMap<>();
        
        for (Appointment app : appointments) {
            // Count by status
            String status = app.getStatus().name();
            byStatus.merge(status, 1L, Long::sum);
            
            // Count by doctor
            String doctorName = "Dr. " + app.getDoctor().getLastName();
            byDoctor.merge(doctorName, 1L, Long::sum);
            
            // Count by date
            LocalDate date = app.getAppointmentDateTime().toLocalDate();
            byDate.merge(date, 1L, Long::sum);
        }
        
        return new AppointmentProcessedData(
                appointments.size(),
                byStatus,
                byDoctor,
                byDate
        );
    }
    
    @Override
    protected AppointmentReportDTO formatReport(AppointmentProcessedData processedData) {
        return new AppointmentReportDTO(
                getReportType(),
                startDate,
                endDate,
                processedData.getTotalAppointments(),
                processedData.getAppointmentsByStatus(),
                processedData.getAppointmentsByDoctor(),
                processedData.getAppointmentsByDate()
        );
    }
    
    @Override
    public String getReportType() {
        return "APPOINTMENT_REPORT";
    }
}

