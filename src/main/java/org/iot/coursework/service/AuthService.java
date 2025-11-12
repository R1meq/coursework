package org.iot.coursework.service;

import lombok.RequiredArgsConstructor;
import org.iot.coursework.dto.auth.*;
import org.iot.coursework.entity.Administrator;
import org.iot.coursework.entity.Doctor;
import org.iot.coursework.entity.Patient;
import org.iot.coursework.entity.Specialization;
import org.iot.coursework.entity.User;
import org.iot.coursework.entity.enums.UserRole;
import org.iot.coursework.exception.DuplicateResourceException;
import org.iot.coursework.exception.ResourceNotFoundException;
import org.iot.coursework.repository.AdministratorRepository;
import org.iot.coursework.repository.DoctorRepository;
import org.iot.coursework.repository.PatientRepository;
import org.iot.coursework.repository.SpecializationRepository;
import org.iot.coursework.repository.UserRepository;
import org.iot.coursework.security.JwtUtil;
import org.iot.coursework.security.UserDetailsImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AdministratorRepository administratorRepository;
    private final SpecializationRepository specializationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtil.generateToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        User user = userRepository.findByEmail(userDetails.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userDetails.getEmail()));

        return new AuthResponse(
                jwt,
                userDetails.getId(),
                userDetails.getEmail(),
                userDetails.getAuthorities().iterator().next().getAuthority(),
                user.getFirstName() + " " + user.getLastName()
        );
    }

    @Transactional
    public AuthResponse registerPatient(RegisterPatientRequest request) {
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

        String jwt = jwtUtil.generateTokenFromEmail(savedPatient.getEmail());

        return new AuthResponse(
                jwt,
                savedPatient.getId(),
                savedPatient.getEmail(),
                "ROLE_" + savedPatient.getRole().name(),
                savedPatient.getFirstName() + " " + savedPatient.getLastName()
        );
    }

    @Transactional
    public AuthResponse registerDoctor(RegisterDoctorRequest request) {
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

        Doctor savedDoctor = doctorRepository.save(doctor);

        String jwt = jwtUtil.generateTokenFromEmail(savedDoctor.getEmail());

        return new AuthResponse(
                jwt,
                savedDoctor.getId(),
                savedDoctor.getEmail(),
                "ROLE_" + savedDoctor.getRole().name(),
                savedDoctor.getFirstName() + " " + savedDoctor.getLastName()
        );
    }

    @Transactional
    public AuthResponse registerAdministrator(RegisterAdminRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        Administrator administrator = new Administrator();
        administrator.setFirstName(request.getFirstName());
        administrator.setLastName(request.getLastName());
        administrator.setMiddleName(request.getMiddleName());
        administrator.setEmail(request.getEmail());
        administrator.setPhoneNumber(request.getPhoneNumber());
        administrator.setPassword(passwordEncoder.encode(request.getPassword()));
        administrator.setRole(UserRole.ADMINISTRATOR);
        administrator.setAccessLevel(request.getAccessLevel() != null ? request.getAccessLevel() : 1);

        Administrator savedAdmin = administratorRepository.save(administrator);

        String jwt = jwtUtil.generateTokenFromEmail(savedAdmin.getEmail());

        return new AuthResponse(
                jwt,
                savedAdmin.getId(),
                savedAdmin.getEmail(),
                "ROLE_" + savedAdmin.getRole().name(),
                savedAdmin.getFirstName() + " " + savedAdmin.getLastName()
        );
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return userRepository.findByEmail(userDetails.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userDetails.getEmail()));
    }
}

