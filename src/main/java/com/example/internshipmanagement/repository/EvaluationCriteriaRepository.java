package com.example.internshipmanagement.repository;

import com.example.internshipmanagement.entity.EvaluationCriteria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EvaluationCriteriaRepository extends JpaRepository<EvaluationCriteria, Long> {
    Optional<EvaluationCriteria> findByCriterionName(String criterionName);
}