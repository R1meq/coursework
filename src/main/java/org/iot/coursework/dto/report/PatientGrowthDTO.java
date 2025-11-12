package org.iot.coursework.dto.report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientGrowthDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private Long totalNewPatients;
    private Map<LocalDate, Long> patientsByDate;
    private Double averageGrowthRate;
}

