package org.iot.coursework.dto.specialization;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpecializationDTO {
    private Long id;
    
    @NotBlank(message = "Specialization name is required")
    private String name;
    
    private String description;
}

