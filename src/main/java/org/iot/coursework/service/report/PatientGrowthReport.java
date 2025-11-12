package org.iot.coursework.service.report;

import lombok.extern.slf4j.Slf4j;
import org.iot.coursework.dto.report.PatientGrowthDTO;
import org.iot.coursework.entity.Patient;
import org.iot.coursework.repository.PatientRepository;
import org.iot.coursework.service.report.data.PatientGrowthProcessedData;
import org.iot.coursework.service.report.data.PatientGrowthRawData;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Concrete implementation: Report for new patient dynamics
 * Fully type-safe data flow: PatientGrowthRawData -> PatientGrowthProcessedData -> PatientGrowthDTO
 */
@Slf4j
public class PatientGrowthReport extends Report<PatientGrowthRawData, PatientGrowthProcessedData, PatientGrowthDTO> {
    
    private final PatientRepository patientRepository;
    
    public PatientGrowthReport(PatientRepository patientRepository,
                              LocalDate startDate,
                              LocalDate endDate) {
        super(startDate, endDate);
        this.patientRepository = patientRepository;
    }
    
    @Override
    protected PatientGrowthRawData fetchData() {
        log.info("Fetching new patients from {} to {}", startDate, endDate);
        
        List<Patient> newPatients = patientRepository.findAll().stream()
                .filter(patient -> {
                    LocalDate createdDate = patient.getCreatedAt().toLocalDate();
                    return !createdDate.isBefore(startDate) && !createdDate.isAfter(endDate);
                })
                .collect(Collectors.toList());
        
        return new PatientGrowthRawData(newPatients);
    }
    
    @Override
    protected PatientGrowthProcessedData processData(PatientGrowthRawData rawData) {
        List<Patient> newPatients = rawData.getNewPatients();
        
        Map<LocalDate, Long> patientsByDate = new HashMap<>();
        
        for (Patient patient : newPatients) {
            LocalDate createdDate = patient.getCreatedAt().toLocalDate();
            patientsByDate.merge(createdDate, 1L, Long::sum);
        }
        
        // Calculate growth rate
        long total = newPatients.size();
        long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        double averageGrowthRate = days > 0 ? (total * 1.0 / days) : 0.0;
        
        return new PatientGrowthProcessedData(
                total,
                patientsByDate,
                Math.round(averageGrowthRate * 100.0) / 100.0
        );
    }
    
    @Override
    protected PatientGrowthDTO formatReport(PatientGrowthProcessedData processedData) {
        return new PatientGrowthDTO(
                startDate,
                endDate,
                processedData.getTotalNewPatients(),
                processedData.getPatientsByDate(),
                null // Average Growth Rate removed
        );
    }
    
    @Override
    public String getReportType() {
        return "PATIENT_GROWTH_REPORT";
    }
}

