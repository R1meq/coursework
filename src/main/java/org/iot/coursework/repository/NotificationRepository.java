package org.iot.coursework.repository;

import org.iot.coursework.entity.Notification;
import org.iot.coursework.entity.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByStatus(NotificationStatus status);
    
    List<Notification> findByStatusAndSentAtBefore(NotificationStatus status, LocalDateTime time);
    
    List<Notification> findByAppointmentId(Long appointmentId);
}

