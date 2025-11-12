package org.iot.coursework.service.report.data;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

/**
 * Processed data for patient growth report
 */
@Data
@AllArgsConstructor
public class PatientGrowthProcessedData {
    private long totalNewPatients;
    private Map<LocalDate, Long> patientsByDate;
    private double averageGrowthRate;
}

