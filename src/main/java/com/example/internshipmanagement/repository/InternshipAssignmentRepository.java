package com.example.internshipmanagement.repository;

import com.example.internshipmanagement.entity.InternshipAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InternshipAssignmentRepository extends JpaRepository<InternshipAssignment, Long> {
    List<InternshipAssignment> findByStudent_StudentId(Long studentId);
    List<InternshipAssignment> findByMentor_MentorId(Long mentorId);
    Optional<InternshipAssignment> findByStudent_StudentIdAndPhase_PhaseId(Long studentId, Long phaseId);
    boolean existsByMentor_MentorIdAndStudent_StudentId(Long mentorId, Long studentId);
}