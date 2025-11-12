package org.iot.coursework.repository;

import org.iot.coursework.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    
    @Query("SELECT DISTINCT d FROM Doctor d JOIN FETCH d.specializations s WHERE s.id = :specializationId")
    List<Doctor> findBySpecializationId(@Param("specializationId") Long specializationId);
}

