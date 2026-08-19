package com.example.internshipmanagement.repository;

import com.example.internshipmanagement.entity.AssessmentRound;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssessmentRoundRepository extends JpaRepository<AssessmentRound, Long> {
    List<AssessmentRound> findByPhase_PhaseId(Long phaseId);
}