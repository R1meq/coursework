package org.iot.coursework.repository;

import org.iot.coursework.entity.Specialization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface SpecializationRepository extends JpaRepository<Specialization, Long> {
    
    Set<Specialization> findByIdIn(Set<Long> ids);
}

