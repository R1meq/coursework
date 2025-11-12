package org.iot.coursework.dto.doctor;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorSummaryDTO {
    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private Integer experience;
    private LocalTime workingHoursStart;
    private LocalTime workingHoursEnd;
    private List<String> specializations;
}

