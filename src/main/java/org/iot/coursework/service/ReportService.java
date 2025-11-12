package org.iot.coursework.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.iot.coursework.dto.report.AppointmentReportDTO;
import org.iot.coursework.dto.report.DoctorWorkloadDTO;
import org.iot.coursework.dto.report.PatientGrowthDTO;
import org.iot.coursework.dto.report.ReportRequest;
import org.iot.coursework.service.report.AppointmentReport;
import org.iot.coursework.service.report.DoctorWorkloadReport;
import org.iot.coursework.service.report.PatientGrowthReport;
import org.iot.coursework.service.report.ReportFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for generating reports using Factory and Template Method patterns
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {
    
    private final ReportFactory reportFactory;
    
    /**
     * Generate appointment report with fully type-safe data flow
     */
    public AppointmentReportDTO generateAppointmentReport(ReportRequest request) {
        log.info("Generating appointment report from {} to {}", request.getStartDate(), request.getEndDate());
        
        AppointmentReport report = reportFactory.createAppointmentReport(
                request.getStartDate(), 
                request.getEndDate()
        );
        
        return report.generateReport();
    }
    
    /**
     * Generate doctor workload report with fully type-safe data flow
     */
    public List<DoctorWorkloadDTO> generateDoctorWorkloadReport(ReportRequest request) {
        log.info("Generating doctor workload report from {} to {}", request.getStartDate(), request.getEndDate());
        
        DoctorWorkloadReport report = reportFactory.createDoctorWorkloadReport(
                request.getStartDate(), 
                request.getEndDate()
        );
        
        return report.generateReport();
    }
    
    /**
     * Generate patient growth report with fully type-safe data flow
     */
    public PatientGrowthDTO generatePatientGrowthReport(ReportRequest request) {
        log.info("Generating patient growth report from {} to {}", request.getStartDate(), request.getEndDate());
        
        PatientGrowthReport report = reportFactory.createPatientGrowthReport(
                request.getStartDate(), 
                request.getEndDate()
        );
        
        return report.generateReport();
    }
}

