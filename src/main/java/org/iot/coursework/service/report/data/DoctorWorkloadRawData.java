package org.iot.coursework.service.report.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.iot.coursework.entity.Appointment;
import org.iot.coursework.entity.Doctor;

import java.util.List;

/**
 * Raw data fetched from database for doctor workload report
 */
@Data
@AllArgsConstructor
public class DoctorWorkloadRawData {
    private List<Doctor> doctors;
    private List<Appointment> appointments;
}

