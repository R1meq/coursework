package org.iot.coursework.service.report.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.iot.coursework.entity.Appointment;

import java.util.List;

/**
 * Raw data fetched from database for appointment report
 */
@Data
@AllArgsConstructor
public class AppointmentRawData {
    private List<Appointment> appointments;
}

