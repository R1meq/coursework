package org.iot.coursework.service.report;

import lombok.RequiredArgsConstructor;
import org.iot.coursework.repository.AppointmentRepository;
import org.iot.coursework.repository.DoctorRepository;
import org.iot.coursework.repository.PatientRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Factory Pattern: Creates different types of reports
 * Encapsulates object creation logic
 */
@Component
@RequiredArgsConstructor
public class ReportFactory {
    
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    
    /**
     * Factory method to create appointment report
     * Returns report with full type-safe data flow
     */
    public AppointmentReport createAppointmentReport(LocalDate startDate, LocalDate endDate) {
        return new AppointmentReport(appointmentRepository, startDate, endDate);
    }
    
    /**
     * Factory method to create doctor workload report
     * Returns report with full type-safe data flow
     */
    public DoctorWorkloadReport createDoctorWorkloadReport(LocalDate startDate, LocalDate endDate) {
        return new DoctorWorkloadReport(doctorRepository, appointmentRepository, startDate, endDate);
    }
    
    /**
     * Factory method to create patient growth report
     * Returns report with full type-safe data flow
     */
    public PatientGrowthReport createPatientGrowthReport(LocalDate startDate, LocalDate endDate) {
        return new PatientGrowthReport(patientRepository, startDate, endDate);
    }
}

