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
import org.iot.coursework.dto.doctor.DoctorSummaryDTO;
import org.iot.coursework.dto.specialization.SpecializationDTO;
import org.iot.coursework.service.SpecializationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/specializations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Specializations", description = "Medical specialization management")
@SecurityRequirement(name = "bearerAuth")
public class SpecializationController {
    
    private final SpecializationService specializationService;
    
    @Operation(summary = "Get all specializations", description = "Get all medical specializations (available to all authenticated users)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Specializations retrieved successfully",
                    content = @Content(schema = @Schema(implementation = SpecializationDTO.class)))
    })
    @GetMapping
    public ResponseEntity<List<SpecializationDTO>> getAllSpecializations() {
        return ResponseEntity.ok(specializationService.getAllSpecializations());
    }
    
    @Operation(summary = "Get specialization by ID", description = "Get specialization details by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Specialization retrieved successfully",
                    content = @Content(schema = @Schema(implementation = SpecializationDTO.class))),
            @ApiResponse(responseCode = "404", description = "Specialization not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<SpecializationDTO> getSpecializationById(@PathVariable Long id) {
        return ResponseEntity.ok(specializationService.getSpecializationById(id));
    }
    
    @Operation(summary = "Get doctors by specialization", description = "Get all doctors with a specific specialization")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Doctors retrieved successfully",
                    content = @Content(schema = @Schema(implementation = DoctorSummaryDTO.class))),
            @ApiResponse(responseCode = "404", description = "Specialization not found")
    })
    @GetMapping("/{id}/doctors")
    public ResponseEntity<List<DoctorSummaryDTO>> getDoctorsBySpecialization(@PathVariable Long id) {
        return ResponseEntity.ok(specializationService.getDoctorsBySpecialization(id));
    }
    
    @Operation(summary = "Create specialization", description = "Admin creates a new medical specialization")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Specialization created successfully",
                    content = @Content(schema = @Schema(implementation = SpecializationDTO.class))),
            @ApiResponse(responseCode = "400", description = "Bad request - validation error"),
            @ApiResponse(responseCode = "409", description = "Specialization name already exists")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<SpecializationDTO> createSpecialization(@Valid @RequestBody SpecializationDTO dto) {
        SpecializationDTO created = specializationService.createSpecialization(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @Operation(summary = "Update specialization", description = "Admin updates specialization information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Specialization updated successfully",
                    content = @Content(schema = @Schema(implementation = SpecializationDTO.class))),
            @ApiResponse(responseCode = "404", description = "Specialization not found"),
            @ApiResponse(responseCode = "409", description = "Specialization name already exists")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<SpecializationDTO> updateSpecialization(
            @PathVariable Long id,
            @Valid @RequestBody SpecializationDTO dto) {
        return ResponseEntity.ok(specializationService.updateSpecialization(id, dto));
    }
    
    @Operation(summary = "Delete specialization", description = "Admin deletes a specialization from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Specialization deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Specialization not found")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<MessageResponse> deleteSpecialization(@PathVariable Long id) {
        specializationService.deleteSpecialization(id);
        return ResponseEntity.ok(new MessageResponse("Specialization deleted successfully"));
    }
}

