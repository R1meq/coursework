package org.iot.coursework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.iot.coursework.dto.auth.MessageResponse;
import org.iot.coursework.dto.auth.RegisterDoctorRequest;
import org.iot.coursework.dto.auth.RegisterPatientRequest;
import org.iot.coursework.dto.patient.PatientDTO;
import org.iot.coursework.dto.patient.UpdatePatientRequest;
import org.iot.coursework.entity.Doctor;
import org.iot.coursework.service.DoctorService;
import org.iot.coursework.service.PatientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Admin", description = "Administrator operations (manage doctors, patients, specializations)")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final DoctorService doctorService;
    private final PatientService patientService;

    // ========== DOCTOR MANAGEMENT ==========

    @Operation(summary = "Create doctor", description = "Admin creates a new doctor account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Doctor created successfully",
                    content = @Content(schema = @Schema(implementation = Doctor.class))),
            @ApiResponse(responseCode = "400", description = "Bad request - validation error"),
            @ApiResponse(responseCode = "409", description = "Email or license number already exists")
    })
    @PostMapping("/doctors")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<Doctor> createDoctor(@Valid @RequestBody RegisterDoctorRequest request) {
        Doctor doctor = doctorService.createDoctor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(doctor);
    }

    @Operation(summary = "Get all doctors", description = "Admin views all doctors in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Doctors retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Doctor.class)))
    })
    @GetMapping("/doctors")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }

    @Operation(summary = "Update doctor", description = "Admin updates doctor information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Doctor updated successfully",
                    content = @Content(schema = @Schema(implementation = Doctor.class))),
            @ApiResponse(responseCode = "404", description = "Doctor not found"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PutMapping("/doctors/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable Long id, @Valid @RequestBody RegisterDoctorRequest request) {
        Doctor doctor = doctorService.updateDoctor(id, request);
        return ResponseEntity.ok(doctor);
    }

    @Operation(summary = "Delete doctor", description = "Admin deletes a doctor from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Doctor deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Doctor not found")
    })
    @DeleteMapping("/doctors/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<MessageResponse> deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return ResponseEntity.ok(new MessageResponse("Doctor deleted successfully"));
    }

    // ========== PATIENT MANAGEMENT ==========

    @Operation(summary = "Create patient", description = "Admin creates a new patient account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Patient created successfully",
                    content = @Content(schema = @Schema(implementation = PatientDTO.class))),
            @ApiResponse(responseCode = "400", description = "Bad request - validation error"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PostMapping("/patients")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<PatientDTO> createPatient(@Valid @RequestBody RegisterPatientRequest request) {
        PatientDTO patient = patientService.createPatient(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(patient);
    }

    @Operation(summary = "Get all patients", description = "Admin views all patients in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Patients retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PatientDTO.class)))
    })
    @GetMapping("/patients")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<List<PatientDTO>> getAllPatients() {
        List<PatientDTO> patients = patientService.getAllPatients();
        return ResponseEntity.ok(patients);
    }

    @Operation(summary = "Get patient by ID", description = "Admin views patient details by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Patient retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PatientDTO.class))),
            @ApiResponse(responseCode = "404", description = "Patient not found")
    })
    @GetMapping("/patients/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<PatientDTO> getPatient(@PathVariable Long id) {
        PatientDTO patient = patientService.getPatientById(id);
        return ResponseEntity.ok(patient);
    }

    @Operation(summary = "Update patient", description = "Admin updates patient information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Patient updated successfully",
                    content = @Content(schema = @Schema(implementation = PatientDTO.class))),
            @ApiResponse(responseCode = "404", description = "Patient not found"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PutMapping("/patients/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<PatientDTO> updatePatient(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePatientRequest request) {
        PatientDTO patient = patientService.updatePatient(id, request);
        return ResponseEntity.ok(patient);
    }

    @Operation(summary = "Delete patient", description = "Admin deletes a patient from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Patient deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Patient not found")
    })
    @DeleteMapping("/patients/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<MessageResponse> deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
        return ResponseEntity.ok(new MessageResponse("Patient deleted successfully"));
    }
}

