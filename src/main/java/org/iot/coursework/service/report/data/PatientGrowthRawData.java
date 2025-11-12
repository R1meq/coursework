package org.iot.coursework.service.report.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.iot.coursework.entity.Patient;

import java.util.List;

/**
 * Raw data fetched from database for patient growth report
 */
@Data
@AllArgsConstructor
public class PatientGrowthRawData {
    private List<Patient> newPatients;
}

