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
import org.iot.coursework.dto.appointment.AppointmentRequest;
import org.iot.coursework.dto.appointment.AppointmentResponse;
import org.iot.coursework.dto.auth.MessageResponse;
import org.iot.coursework.entity.User;
import org.iot.coursework.service.AppointmentService;
import org.iot.coursework.service.AuthService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Patient Cabinet Controller
 * Provides endpoints for patient-specific operations
 */
@RestController
@RequestMapping("/api/patient")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Patient", description = "Patient-specific operations (appointments, bookings)")
@SecurityRequirement(name = "bearerAuth")
public class PatientController {
    
    private final AppointmentService appointmentService;
    private final AuthService authService;
    
    @Operation(summary = "Book appointment", description = "Book a new appointment with a doctor")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Appointment booked successfully",
                    content = @Content(schema = @Schema(implementation = AppointmentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request - validation error"),
            @ApiResponse(responseCode = "404", description = "Doctor or patient not found"),
            @ApiResponse(responseCode = "409", description = "Appointment time slot not available")
    })
    @PostMapping("/appointments")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<AppointmentResponse> bookAppointment(@Valid @RequestBody AppointmentRequest request) {
        User currentUser = authService.getCurrentUser();
        request.setPatientId(currentUser.getId()); // Ensure patient books for themselves
        
        AppointmentResponse response = appointmentService.bookAppointment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @Operation(summary = "Get my appointments", description = "Get all appointments for the current patient")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Appointments retrieved successfully",
                    content = @Content(schema = @Schema(implementation = AppointmentResponse.class)))
    })
    @GetMapping("/appointments")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<AppointmentResponse>> getMyAppointments() {
        User currentUser = authService.getCurrentUser();
        return ResponseEntity.ok(appointmentService.getPatientAppointments(currentUser.getId()));
    }
    
    @Operation(summary = "Cancel appointment", description = "Cancel an appointment by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Appointment cancelled successfully"),
            @ApiResponse(responseCode = "404", description = "Appointment not found"),
            @ApiResponse(responseCode = "400", description = "Cannot cancel appointment")
    })
    @DeleteMapping("/appointments/{id}")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<MessageResponse> cancelAppointment(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "Cancelled by patient") String reason) {
        appointmentService.cancelAppointment(id, reason);
        return ResponseEntity.ok(new MessageResponse("Appointment cancelled successfully"));
    }
    
    @Operation(summary = "Get available slots", description = "Get available time slots for a doctor on a specific date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Available slots retrieved",
                    content = @Content(schema = @Schema(implementation = LocalDateTime.class))),
            @ApiResponse(responseCode = "404", description = "Doctor not found")
    })
    @GetMapping("/doctors/{doctorId}/available-slots")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<LocalDateTime>> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        return ResponseEntity.ok(appointmentService.getAvailableSlots(doctorId, date));
    }
}

