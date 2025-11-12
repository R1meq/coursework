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
import org.iot.coursework.dto.report.AppointmentReportDTO;
import org.iot.coursework.dto.report.DoctorWorkloadDTO;
import org.iot.coursework.dto.report.PatientGrowthDTO;
import org.iot.coursework.dto.report.ReportRequest;
import org.iot.coursework.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Report Controller for administrators
 * Generates various reports using Factory and Template Method patterns
 * All methods return specific, strongly-typed DTOs
 */
@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Reports", description = "Administrative reports (appointments, workload, patient growth)")
@SecurityRequirement(name = "bearerAuth")
public class ReportController {
    
    private final ReportService reportService;
    
    @Operation(summary = "Generate appointment report", 
            description = "Generate appointment statistics report (total appointments, by status, by doctor, by date)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report generated successfully",
                    content = @Content(schema = @Schema(implementation = AppointmentReportDTO.class))),
            @ApiResponse(responseCode = "400", description = "Bad request - invalid date range")
    })
    @PostMapping("/appointments")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<AppointmentReportDTO> generateAppointmentReport(
            @Valid @RequestBody ReportRequest request) {
        
        AppointmentReportDTO report = reportService.generateAppointmentReport(request);
        return ResponseEntity.ok(report);
    }
    
    @Operation(summary = "Generate doctor workload report", 
            description = "Generate doctor workload statistics (total appointments, completion rate, average per day)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report generated successfully",
                    content = @Content(schema = @Schema(implementation = DoctorWorkloadDTO.class))),
            @ApiResponse(responseCode = "400", description = "Bad request - invalid date range")
    })
    @PostMapping("/doctor-workload")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<List<DoctorWorkloadDTO>> generateDoctorWorkloadReport(
            @Valid @RequestBody ReportRequest request) {
        
        List<DoctorWorkloadDTO> report = reportService.generateDoctorWorkloadReport(request);
        return ResponseEntity.ok(report);
    }
    
    @Operation(summary = "Generate patient growth report", 
            description = "Generate patient growth statistics (new patients, growth rate, patients by date)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report generated successfully",
                    content = @Content(schema = @Schema(implementation = PatientGrowthDTO.class))),
            @ApiResponse(responseCode = "400", description = "Bad request - invalid date range")
    })
    @PostMapping("/patient-growth")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<PatientGrowthDTO> generatePatientGrowthReport(
            @Valid @RequestBody ReportRequest request) {
        
        PatientGrowthDTO report = reportService.generatePatientGrowthReport(request);
        return ResponseEntity.ok(report);
    }
}

