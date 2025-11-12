package org.iot.coursework.service.report;

import java.time.LocalDate;

/**
 * Template Method Pattern: Abstract class defining the skeleton of report generation
 * Subclasses implement specific steps with strongly-typed data flow
 * 
 * @param <TRaw> The type of raw data fetched from database
 * @param <TProcessed> The type of processed/aggregated data
 * @param <TResult> The type of final report result (DTO)
 */
public abstract class Report<TRaw, TProcessed, TResult> {
    
    protected LocalDate startDate;
    protected LocalDate endDate;
    
    public Report(LocalDate startDate, LocalDate endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    /**
     * Template method: defines the skeleton of report generation algorithm
     * Steps are called in a specific order with type-safe data flow
     * 
     * @return Specific report result type
     */
    public final TResult generateReport() {
        validateDates();
        TRaw rawData = fetchData();
        TProcessed processedData = processData(rawData);
        return formatReport(processedData);
    }
    
    /**
     * Common validation logic
     * Validates that start date is before or equal to end date
     * Allows future dates for reporting on scheduled appointments
     */
    private void validateDates() {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before or equal to end date");
        }
        // Allow future dates for reporting on scheduled appointments
        // No additional restrictions on date ranges
    }
    
    /**
     * Hook methods to be implemented by subclasses - all strongly typed
     */
    protected abstract TRaw fetchData();
    protected abstract TProcessed processData(TRaw rawData);
    protected abstract TResult formatReport(TProcessed processedData);
    
    public abstract String getReportType();
}

