package org.iot.coursework.service;

import lombok.RequiredArgsConstructor;
import org.iot.coursework.dto.doctor.DoctorSummaryDTO;
import org.iot.coursework.dto.specialization.SpecializationDTO;
import org.iot.coursework.entity.Doctor;
import org.iot.coursework.entity.Specialization;
import org.iot.coursework.exception.DuplicateResourceException;
import org.iot.coursework.exception.ResourceNotFoundException;
import org.iot.coursework.repository.DoctorRepository;
import org.iot.coursework.repository.SpecializationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SpecializationService {
    
    private final SpecializationRepository specializationRepository;
    private final DoctorRepository doctorRepository;
    
    @Transactional
    public SpecializationDTO createSpecialization(SpecializationDTO dto) {
        if (specializationRepository.findAll().stream()
                .anyMatch(s -> s.getName().equalsIgnoreCase(dto.getName()))) {
            throw new DuplicateResourceException("Specialization", "name", dto.getName());
        }
        
        Specialization specialization = new Specialization();
        specialization.setName(dto.getName());
        specialization.setDescription(dto.getDescription());
        
        Specialization saved = specializationRepository.save(specialization);
        return mapToDTO(saved);
    }
    
    public List<SpecializationDTO> getAllSpecializations() {
        return specializationRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    public SpecializationDTO getSpecializationById(Long id) {
        Specialization specialization = specializationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialization", "id", id));
        return mapToDTO(specialization);
    }
    
    @Transactional(readOnly = true)
    public List<DoctorSummaryDTO> getDoctorsBySpecialization(Long specializationId) {
        // Verify specialization exists
        if (!specializationRepository.existsById(specializationId)) {
            throw new ResourceNotFoundException("Specialization", "id", specializationId);
        }
        
        // Query doctors directly using JOIN to avoid bidirectional relationship issues
        List<Doctor> doctors = doctorRepository.findBySpecializationId(specializationId);
        
        // Map to DTO immediately to avoid any circular reference issues
        return doctors.stream()
                .map(this::mapDoctorToSummary)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public SpecializationDTO updateSpecialization(Long id, SpecializationDTO dto) {
        Specialization specialization = specializationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialization", "id", id));
        
        specialization.setName(dto.getName());
        specialization.setDescription(dto.getDescription());
        
        Specialization updated = specializationRepository.save(specialization);
        return mapToDTO(updated);
    }
    
    @Transactional
    public void deleteSpecialization(Long id) {
        Specialization specialization = specializationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialization", "id", id));
        specializationRepository.delete(specialization);
    }
    
    private SpecializationDTO mapToDTO(Specialization specialization) {
        return new SpecializationDTO(
                specialization.getId(),
                specialization.getName(),
                specialization.getDescription()
        );
    }
    
    private DoctorSummaryDTO mapDoctorToSummary(Doctor doctor) {
        // Safely extract specialization names, handling potential null or empty sets
        List<String> specializationNames = doctor.getSpecializations() != null 
                ? doctor.getSpecializations().stream()
                        .map(Specialization::getName)
                        .collect(Collectors.toList())
                : List.of();
        
        return new DoctorSummaryDTO(
                doctor.getId(),
                "Dr. " + doctor.getFirstName() + " " + doctor.getLastName(),
                doctor.getEmail(),
                doctor.getPhoneNumber(),
                doctor.getExperience(),
                doctor.getWorkingHoursStart(),
                doctor.getWorkingHoursEnd(),
                specializationNames
        );
    }
}

