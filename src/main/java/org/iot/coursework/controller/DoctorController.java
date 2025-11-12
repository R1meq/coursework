package org.iot.coursework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.iot.coursework.dto.appointment.AppointmentResponse;
import org.iot.coursework.dto.auth.MessageResponse;
import org.iot.coursework.entity.User;
import org.iot.coursework.service.AppointmentService;
import org.iot.coursework.service.AuthService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Doctor Cabinet Controller
 * Provides endpoints for doctor-specific operations
 */
@RestController
@RequestMapping("/api/doctor")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Doctor", description = "Doctor-specific operations (schedule, appointments)")
@SecurityRequirement(name = "bearerAuth")
public class DoctorController {
    
    private final AppointmentService appointmentService;
    private final AuthService authService;
    
    @Operation(summary = "Get my schedule", description = "Get upcoming SCHEDULED appointments for the current doctor (not completed)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Schedule retrieved successfully",
                    content = @Content(schema = @Schema(implementation = AppointmentResponse.class)))
    })
    @GetMapping("/schedule")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<AppointmentResponse>> getMySchedule() {
        User currentUser = authService.getCurrentUser();
        return ResponseEntity.ok(appointmentService.getDoctorSchedule(currentUser.getId()));
    }
    
    @Operation(summary = "Get appointment history", description = "Get COMPLETED appointments history for the current doctor")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "History retrieved successfully",
                    content = @Content(schema = @Schema(implementation = AppointmentResponse.class)))
    })
    @GetMapping("/appointments/history")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<AppointmentResponse>> getAppointmentHistory() {
        User currentUser = authService.getCurrentUser();
        return ResponseEntity.ok(appointmentService.getDoctorAppointmentHistory(currentUser.getId()));
    }
    
    @Operation(summary = "Get available slots", description = "Get available time slots for the current doctor on a specific date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Available slots retrieved",
                    content = @Content(schema = @Schema(implementation = LocalDateTime.class)))
    })
    @GetMapping("/available-slots")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<LocalDateTime>> getAvailableSlots(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        User currentUser = authService.getCurrentUser();
        return ResponseEntity.ok(appointmentService.getAvailableSlots(currentUser.getId(), date));
    }
    
    @Operation(summary = "Confirm appointment", description = "Confirm/complete an appointment (change status to COMPLETED)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Appointment confirmed successfully"),
            @ApiResponse(responseCode = "404", description = "Appointment not found"),
            @ApiResponse(responseCode = "400", description = "Cannot confirm appointment")
    })
    @PutMapping("/appointments/{id}/confirm")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<MessageResponse> confirmAppointment(@PathVariable Long id) {
        appointmentService.confirmAppointment(id);
        return ResponseEntity.ok(new MessageResponse("Appointment confirmed successfully"));
    }
}

