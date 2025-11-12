package org.iot.coursework.service;

import lombok.RequiredArgsConstructor;
import org.iot.coursework.dto.auth.RegisterDoctorRequest;
import org.iot.coursework.entity.Doctor;
import org.iot.coursework.entity.Specialization;
import org.iot.coursework.entity.enums.UserRole;
import org.iot.coursework.exception.DuplicateResourceException;
import org.iot.coursework.exception.ResourceNotFoundException;
import org.iot.coursework.repository.DoctorRepository;
import org.iot.coursework.repository.SpecializationRepository;
import org.iot.coursework.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final SpecializationRepository specializationRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Doctor createDoctor(RegisterDoctorRequest request) {
        // Validate email not taken
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        Doctor doctor = new Doctor();
        doctor.setFirstName(request.getFirstName());
        doctor.setLastName(request.getLastName());
        doctor.setMiddleName(request.getMiddleName());
        doctor.setEmail(request.getEmail());
        doctor.setPhoneNumber(request.getPhoneNumber());
        doctor.setPassword(passwordEncoder.encode(request.getPassword()));
        doctor.setRole(UserRole.DOCTOR);
        // License Number and Education removed
        doctor.setExperience(request.getExperience());
        doctor.setWorkingHoursStart(request.getWorkingHoursStart());
        doctor.setWorkingHoursEnd(request.getWorkingHoursEnd());

        // Add specializations if provided
        if (request.getSpecializationIds() != null && !request.getSpecializationIds().isEmpty()) {
            Set<Specialization> specializations = specializationRepository.findByIdIn(request.getSpecializationIds());
            doctor.setSpecializations(specializations);
        } else {
            doctor.setSpecializations(new HashSet<>());
        }

        return doctorRepository.save(doctor);
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", id));
    }

    @Transactional
    public Doctor updateDoctor(Long id, RegisterDoctorRequest request) {
        Doctor doctor = getDoctorById(id);

        // Check if email is taken by another user
        if (!doctor.getEmail().equals(request.getEmail()) && 
            userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        doctor.setFirstName(request.getFirstName());
        doctor.setLastName(request.getLastName());
        doctor.setMiddleName(request.getMiddleName());
        doctor.setEmail(request.getEmail());
        doctor.setPhoneNumber(request.getPhoneNumber());
        
        // Only update password if provided
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            doctor.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        
        // License Number and Education removed
        doctor.setExperience(request.getExperience());
        doctor.setWorkingHoursStart(request.getWorkingHoursStart());
        doctor.setWorkingHoursEnd(request.getWorkingHoursEnd());

        // Update specializations
        if (request.getSpecializationIds() != null && !request.getSpecializationIds().isEmpty()) {
            Set<Specialization> specializations = specializationRepository.findByIdIn(request.getSpecializationIds());
            doctor.setSpecializations(specializations);
        }

        return doctorRepository.save(doctor);
    }

    @Transactional
    public void deleteDoctor(Long id) {
        Doctor doctor = getDoctorById(id);
        doctorRepository.delete(doctor);
    }

    public List<Doctor> getDoctorsBySpecialization(Long specializationId) {
        return doctorRepository.findAll().stream()
                .filter(doctor -> doctor.getSpecializations().stream()
                        .anyMatch(spec -> spec.getId().equals(specializationId)))
                .toList();
    }
}

