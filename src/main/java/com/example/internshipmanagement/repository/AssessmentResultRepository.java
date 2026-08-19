package com.example.internshipmanagement.repository;

import com.example.internshipmanagement.entity.AssessmentResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AssessmentResultRepository extends JpaRepository<AssessmentResult, Long> {
    List<AssessmentResult> findByAssignment_Student_StudentId(Long studentId);
    List<AssessmentResult> findByAssignment_Mentor_MentorId(Long mentorId);
    Optional<AssessmentResult> findByAssignment_AssignmentIdAndRound_RoundIdAndCriterion_CriterionId(
            Long assignmentId, Long roundId, Long criterionId);
}