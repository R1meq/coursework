package org.iot.coursework.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.iot.coursework.dto.appointment.AppointmentRequest;
import org.iot.coursework.dto.appointment.AppointmentResponse;
import org.iot.coursework.entity.Appointment;
import org.iot.coursework.entity.Doctor;
import org.iot.coursework.entity.Patient;
import org.iot.coursework.entity.enums.AppointmentStatus;
import org.iot.coursework.exception.BadRequestException;
import org.iot.coursework.exception.ResourceNotFoundException;
import org.iot.coursework.repository.AppointmentRepository;
import org.iot.coursework.repository.DoctorRepository;
import org.iot.coursework.repository.PatientRepository;
import org.iot.coursework.service.observer.AppointmentObserver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementing Observer Pattern for appointment management
 * Observers are notified when appointments are created, cancelled, or confirmed
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {
    
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final List<AppointmentObserver> observers = new ArrayList<>();
    
    /**
     * Register an observer to watch appointment events
     */
    public void registerObserver(AppointmentObserver observer) {
        observers.add(observer);
        log.info("Registered observer: {}", observer.getClass().getSimpleName());
    }
    
    /**
     * Notify all observers about appointment creation
     */
    private void notifyAppointmentCreated(Appointment appointment) {
        log.info("Calling notifyAppointmentCreated for {} observers", observers.size());
        for (AppointmentObserver observer : observers) {
            try {
                log.info("Calling observer: {}", observer.getClass().getSimpleName());
                observer.onAppointmentCreated(appointment);
                log.info("Observer {} called successfully", observer.getClass().getSimpleName());
            } catch (Exception e) {
                log.error("Error calling observer {}: {}", observer.getClass().getSimpleName(), e.getMessage(), e);
            }
        }
    }
    
    /**
     * Notify all observers about appointment cancellation
     */
    private void notifyAppointmentCancelled(Appointment appointment) {
        for (AppointmentObserver observer : observers) {
            observer.onAppointmentCancelled(appointment);
        }
    }
    
    /**
     * Notify all observers about appointment confirmation
     */
    private void notifyAppointmentConfirmed(Appointment appointment) {
        for (AppointmentObserver observer : observers) {
            observer.onAppointmentConfirmed(appointment);
        }
    }
    
    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest request) {
        log.info("Booking appointment for patient {} with doctor {} at {}",
                request.getPatientId(), request.getDoctorId(), request.getAppointmentDateTime());
        
        // Validate patient
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.getPatientId()));
        
        // Validate doctor
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", request.getDoctorId()));
        
        // Validate appointment time
        validateAppointmentTime(request.getAppointmentDateTime(), doctor);
        
        // Check if doctor is available
        checkDoctorAvailability(doctor.getId(), request.getAppointmentDateTime());
        
        // Create appointment
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(request.getAppointmentDateTime());
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setNotes(request.getNotes());
        
        Appointment savedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment created with ID: {}", savedAppointment.getId());
        
        // Notify observers
        log.info("Notifying {} observers about appointment creation...", observers.size());
        notifyAppointmentCreated(savedAppointment);
        log.info("Observer notification completed");
        
        return mapToResponse(savedAppointment);
    }
    
    @Transactional
    public void cancelAppointment(Long appointmentId, String reason) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", appointmentId));
        
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BadRequestException("Appointment is already cancelled");
        }
        
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BadRequestException("Cannot cancel completed appointment");
        }
        
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(LocalDateTime.now());
        appointment.setCancellationReason(reason);
        
        appointmentRepository.save(appointment);
        log.info("Appointment {} cancelled", appointmentId);
        
        // Notify observers
        notifyAppointmentCancelled(appointment);
    }
    
    @Transactional
    public void confirmAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", appointmentId));
        
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new BadRequestException("Only scheduled appointments can be confirmed");
        }
        
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);
        log.info("Appointment {} confirmed", appointmentId);
        
        // Notify observers
        notifyAppointmentConfirmed(appointment);
    }
    
    public List<AppointmentResponse> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<AppointmentResponse> getDoctorAppointments(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get doctor's schedule - only SCHEDULED appointments (upcoming appointments)
     */
    public List<AppointmentResponse> getDoctorSchedule(Long doctorId) {
        return appointmentRepository.findByDoctorIdAndStatus(doctorId, AppointmentStatus.SCHEDULED).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get doctor's appointment history - only COMPLETED appointments
     */
    public List<AppointmentResponse> getDoctorAppointmentHistory(Long doctorId) {
        return appointmentRepository.findByDoctorIdAndStatus(doctorId, AppointmentStatus.COMPLETED).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public AppointmentResponse getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));
        return mapToResponse(appointment);
    }
    
    /**
     * Get available time slots for a doctor on a specific date
     */
    public List<LocalDateTime> getAvailableSlots(Long doctorId, LocalDateTime date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", doctorId));
        
        LocalDateTime startOfDay = date.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        // Get existing appointments for that day
        List<Appointment> appointments = appointmentRepository
                .findDoctorAppointmentsInRange(doctorId, startOfDay, endOfDay);
        
        // Generate available slots (e.g., every 30 minutes)
        List<LocalDateTime> availableSlots = new ArrayList<>();
        LocalTime start = doctor.getWorkingHoursStart() != null 
                ? doctor.getWorkingHoursStart() : LocalTime.of(9, 0);
        LocalTime end = doctor.getWorkingHoursEnd() != null 
                ? doctor.getWorkingHoursEnd() : LocalTime.of(17, 0);
        
        LocalDateTime slotTime = date.toLocalDate().atTime(start);
        LocalDateTime endTime = date.toLocalDate().atTime(end);
        
        LocalDateTime now = LocalDateTime.now();
        boolean isToday = date.toLocalDate().equals(now.toLocalDate());
        
        while (slotTime.isBefore(endTime)) {
            final LocalDateTime currentSlot = slotTime;
            // Only consider non-cancelled appointments as booked
            boolean isBooked = appointments.stream()
                    .anyMatch(app -> app.getAppointmentDateTime().equals(currentSlot) 
                            && app.getStatus() != AppointmentStatus.CANCELLED);
            
            // If slot is in the future (or same day but after current time), add it
            if (!isBooked) {
                if (isToday) {
                    // On same day, only show slots after current time
                    if (slotTime.isAfter(now)) {
                        availableSlots.add(slotTime);
                    }
                } else {
                    // Future days, show all available slots
                    availableSlots.add(slotTime);
                }
            }
            
            slotTime = slotTime.plusMinutes(30);
        }
        
        return availableSlots;
    }
    
    private void validateAppointmentTime(LocalDateTime appointmentDateTime, Doctor doctor) {
        // Check if appointment is in the future
        if (appointmentDateTime.isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Appointment time must be in the future");
        }
        
        // Check if within working hours
        LocalTime appointmentTime = appointmentDateTime.toLocalTime();
        LocalTime start = doctor.getWorkingHoursStart() != null 
                ? doctor.getWorkingHoursStart() : LocalTime.of(9, 0);
        LocalTime end = doctor.getWorkingHoursEnd() != null 
                ? doctor.getWorkingHoursEnd() : LocalTime.of(17, 0);
        
        if (appointmentTime.isBefore(start) || appointmentTime.isAfter(end)) {
            throw new BadRequestException(
                    String.format("Appointment must be within doctor's working hours: %s - %s", 
                            start, end));
        }
    }
    
    private void checkDoctorAvailability(Long doctorId, LocalDateTime appointmentDateTime) {
        LocalDateTime start = appointmentDateTime.minusMinutes(15);
        LocalDateTime end = appointmentDateTime.plusMinutes(45); // 30 min appointment + 15 buffer
        
        // Only check for non-cancelled appointments
        List<Appointment> conflictingAppointments = appointmentRepository
                .findDoctorAppointmentsInRange(doctorId, start, end)
                .stream()
                .filter(app -> app.getStatus() != AppointmentStatus.CANCELLED)
                .collect(Collectors.toList());
        
        if (!conflictingAppointments.isEmpty()) {
            throw new BadRequestException("Doctor is not available at this time");
        }
    }
    
    private AppointmentResponse mapToResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getFirstName() + " " + appointment.getPatient().getLastName(),
                appointment.getDoctor().getId(),
                "Dr. " + appointment.getDoctor().getFirstName() + " " + appointment.getDoctor().getLastName(),
                appointment.getAppointmentDateTime(),
                appointment.getStatus().name(),
                appointment.getNotes(),
                appointment.getCreatedAt()
        );
    }
}

