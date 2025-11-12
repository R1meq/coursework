package org.iot.coursework.service.report;

import lombok.extern.slf4j.Slf4j;
import org.iot.coursework.dto.report.DoctorWorkloadDTO;
import org.iot.coursework.entity.Appointment;
import org.iot.coursework.entity.Doctor;
import org.iot.coursework.entity.enums.AppointmentStatus;
import org.iot.coursework.repository.AppointmentRepository;
import org.iot.coursework.repository.DoctorRepository;
import org.iot.coursework.service.report.data.DoctorWorkloadRawData;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete implementation: Report for doctor workload statistics
 * Fully type-safe data flow: DoctorWorkloadRawData -> List<DoctorWorkloadDTO> -> List<DoctorWorkloadDTO>
 */
@Slf4j
public class DoctorWorkloadReport extends Report<DoctorWorkloadRawData, List<DoctorWorkloadDTO>, List<DoctorWorkloadDTO>> {
    
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    
    public DoctorWorkloadReport(DoctorRepository doctorRepository,
                               AppointmentRepository appointmentRepository,
                               LocalDate startDate,
                               LocalDate endDate) {
        super(startDate, endDate);
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }
    
    @Override
    protected DoctorWorkloadRawData fetchData() {
        log.info("Fetching doctor workload data from {} to {}", startDate, endDate);
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59, 999999999); // Include the entire end date
        
        List<Doctor> doctors = doctorRepository.findAll();
        List<Appointment> appointments = appointmentRepository.findAll().stream()
                .filter(app -> {
                    LocalDateTime appTime = app.getAppointmentDateTime();
                    // Include appointments that are on or after start and on or before end
                    return !appTime.isBefore(start) && !appTime.isAfter(end);
                })
                .collect(Collectors.toList());
        
        log.info("Found {} doctors and {} appointments in date range", doctors.size(), appointments.size());
        return new DoctorWorkloadRawData(doctors, appointments);
    }
    
    @Override
    protected List<DoctorWorkloadDTO> processData(DoctorWorkloadRawData rawData) {
        List<Doctor> doctors = rawData.getDoctors();
        List<Appointment> appointments = rawData.getAppointments();
        
        List<DoctorWorkloadDTO> workloadList = new ArrayList<>();
        
        for (Doctor doctor : doctors) {
            List<Appointment> doctorAppointments = appointments.stream()
                    .filter(app -> app.getDoctor().getId().equals(doctor.getId()))
                    .collect(Collectors.toList());
            
            long total = doctorAppointments.size();
            long completed = doctorAppointments.stream()
                    .filter(app -> app.getStatus() == AppointmentStatus.COMPLETED)
                    .count();
            long cancelled = doctorAppointments.stream()
                    .filter(app -> app.getStatus() == AppointmentStatus.CANCELLED)
                    .count();
            
            double completionRate = total > 0 ? (completed * 100.0 / total) : 0.0;
            
            DoctorWorkloadDTO workload = new DoctorWorkloadDTO(
                    doctor.getId(),
                    "Dr. " + doctor.getFirstName() + " " + doctor.getLastName(),
                    total,
                    completed,
                    cancelled,
                    Math.round(completionRate * 100.0) / 100.0,
                    null // Average appointments per day removed
            );
            
            workloadList.add(workload);
        }
        
        return workloadList;
    }
    
    @Override
    protected List<DoctorWorkloadDTO> formatReport(List<DoctorWorkloadDTO> processedData) {
        // Already in final format
        return processedData;
    }
    
    @Override
    public String getReportType() {
        return "DOCTOR_WORKLOAD_REPORT";
    }
}

