package org.iot.coursework.dto.report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorWorkloadDTO {
    private Long doctorId;
    private String doctorName;
    private Long totalAppointments;
    private Long completedAppointments;
    private Long cancelledAppointments;
    private Double completionRate;
    private Double averageAppointmentsPerDay;
}

