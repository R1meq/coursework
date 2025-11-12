package org.iot.coursework.service;

import lombok.RequiredArgsConstructor;
import org.iot.coursework.dto.auth.RegisterPatientRequest;
import org.iot.coursework.dto.patient.PatientDTO;
import org.iot.coursework.dto.patient.UpdatePatientRequest;
import org.iot.coursework.entity.Patient;
import org.iot.coursework.entity.enums.UserRole;
import org.iot.coursework.exception.DuplicateResourceException;
import org.iot.coursework.exception.ResourceNotFoundException;
import org.iot.coursework.repository.PatientRepository;
import org.iot.coursework.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for patient management (admin operations)
 */
@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Create a new patient (admin operation)
     */
    @Transactional
    public PatientDTO createPatient(RegisterPatientRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        Patient patient = new Patient();
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setMiddleName(request.getPaternal()); // Use paternal instead of middleName
        patient.setEmail(request.getEmail());
        patient.setPhoneNumber(request.getPhoneNumber());
        patient.setPassword(passwordEncoder.encode(request.getPassword()));
        patient.setRole(UserRole.PATIENT);
        patient.setDateOfBirth(request.getDateOfBirth());
        // Address field removed

        Patient savedPatient = patientRepository.save(patient);
        return mapToDTO(savedPatient);
    }

    /**
     * Get all patients
     */
    public List<PatientDTO> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get patient by ID
     */
    public PatientDTO getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id));
        return mapToDTO(patient);
    }

    /**
     * Update patient information
     */
    @Transactional
    public PatientDTO updatePatient(Long id, UpdatePatientRequest request) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id));

        // Check if email is taken by another user
        if (!patient.getEmail().equals(request.getEmail()) &&
            userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        // Update patient fields
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setMiddleName(request.getMiddleName());
        patient.setEmail(request.getEmail());
        patient.setPhoneNumber(request.getPhoneNumber());

        // Only update password if provided
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            patient.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        // Update date of birth if provided
        if (request.getDateOfBirth() != null) {
            patient.setDateOfBirth(request.getDateOfBirth());
        }

        // Update address
        patient.setAddress(request.getAddress());

        Patient updatedPatient = patientRepository.save(patient);
        return mapToDTO(updatedPatient);
    }

    /**
     * Delete patient
     */
    @Transactional
    public void deletePatient(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", id));
        patientRepository.delete(patient);
    }

    /**
     * Map Patient entity to PatientDTO
     */
    private PatientDTO mapToDTO(Patient patient) {
        return new PatientDTO(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getMiddleName(),
                patient.getEmail(),
                patient.getPhoneNumber(),
                patient.getDateOfBirth(),
                patient.getAddress(),
                patient.getCreatedAt(),
                patient.getUpdatedAt()
        );
    }
}

