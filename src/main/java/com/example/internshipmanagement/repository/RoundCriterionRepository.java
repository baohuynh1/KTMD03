package com.example.internshipmanagement.repository;

import com.example.internshipmanagement.entity.RoundCriterion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RoundCriterionRepository extends JpaRepository<RoundCriterion, Long> {
    List<RoundCriterion> findByRound_RoundId(Long roundId);
    Optional<RoundCriterion> findByRound_RoundIdAndCriterion_CriterionId(Long roundId, Long criterionId);
}