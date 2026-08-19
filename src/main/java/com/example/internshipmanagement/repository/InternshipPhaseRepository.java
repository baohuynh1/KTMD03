package com.example.internshipmanagement.repository;

import com.example.internshipmanagement.entity.InternshipPhase;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InternshipPhaseRepository extends JpaRepository<InternshipPhase, Long> {
    Optional<InternshipPhase> findByPhaseName(String phaseName);
}
