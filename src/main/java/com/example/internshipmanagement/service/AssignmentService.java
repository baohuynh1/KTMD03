package com.example.internshipmanagement.service;

import com.example.internshipmanagement.dto.request.CreateAssignmentRequest;
import com.example.internshipmanagement.dto.request.UpdateAssignmentStatusRequest;
import com.example.internshipmanagement.dto.response.AssignmentResponse;
import com.example.internshipmanagement.entity.*;
import com.example.internshipmanagement.exception.ApiException;
import com.example.internshipmanagement.repository.*;
import com.example.internshipmanagement.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AssignmentService {

    private final InternshipAssignmentRepository assignmentRepository;
    private final StudentRepository studentRepository;
    private final MentorRepository mentorRepository;
    private final InternshipPhaseRepository phaseRepository;

    public AssignmentService(InternshipAssignmentRepository assignmentRepository,
                             StudentRepository studentRepository,
                             MentorRepository mentorRepository,
                             InternshipPhaseRepository phaseRepository) {
        this.assignmentRepository = assignmentRepository;
        this.studentRepository = studentRepository;
        this.mentorRepository = mentorRepository;
        this.phaseRepository = phaseRepository;
    }

    public List<AssignmentResponse> getAllAssignments(AuthenticatedUser currentUser) {
        List<InternshipAssignment> assignments = switch (currentUser.role()) {
            case "ADMIN" -> assignmentRepository.findAll();
            case "MENTOR" -> assignmentRepository.findByMentor_MentorId(currentUser.userId());
            case "STUDENT" -> assignmentRepository.findByStudent_StudentId(currentUser.userId());
            default -> throw new ApiException(403, "ACCESS_DENIED", "Vai trò không hợp lệ");
        };

        return assignments.stream().map(this::mapToResponse).toList();
    }

    public AssignmentResponse getAssignmentById(Long assignmentId, AuthenticatedUser currentUser) {
        InternshipAssignment assignment = findOrThrow(assignmentId);

        boolean isAdmin = currentUser.role().equals("ADMIN");
        boolean isOwnerStudent = currentUser.role().equals("STUDENT")
                && currentUser.userId().equals(assignment.getStudent().getStudentId());
        boolean isOwnerMentor = currentUser.role().equals("MENTOR")
                && currentUser.userId().equals(assignment.getMentor().getMentorId());

        if (!isAdmin && !isOwnerStudent && !isOwnerMentor) {
            throw new ApiException(403, "ACCESS_DENIED", "Không đủ quyền xem phân công này");
        }

        return mapToResponse(assignment);
    }

    public AssignmentResponse createAssignment(CreateAssignmentRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy sinh viên với ID: " + request.getStudentId()));

        Mentor mentor = mentorRepository.findById(request.getMentorId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy giáo viên với ID: " + request.getMentorId()));

        InternshipPhase phase = phaseRepository.findById(request.getPhaseId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy giai đoạn thực tập với ID: " + request.getPhaseId()));

        if (assignmentRepository.findByStudent_StudentIdAndPhase_PhaseId(
                request.getStudentId(), request.getPhaseId()).isPresent()) {
            throw new ApiException(400, "DUPLICATE_RESOURCE",
                    "Sinh viên này đã được phân công trong giai đoạn thực tập này");
        }

        InternshipAssignment assignment = new InternshipAssignment();
        assignment.setStudent(student);
        assignment.setMentor(mentor);
        assignment.setPhase(phase);
        assignment.setStatus(AssignmentStatus.PENDING);

        return mapToResponse(assignmentRepository.save(assignment));
    }

    public AssignmentResponse updateStatus(Long assignmentId, UpdateAssignmentStatusRequest request) {
        InternshipAssignment assignment = findOrThrow(assignmentId);
        assignment.setStatus(request.getStatus());
        return mapToResponse(assignmentRepository.save(assignment));
    }

    private InternshipAssignment findOrThrow(Long assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy phân công thực tập với ID: " + assignmentId));
    }

    private AssignmentResponse mapToResponse(InternshipAssignment a) {
        return new AssignmentResponse(
                a.getAssignmentId(),
                a.getStudent().getStudentId(), a.getStudent().getUser().getFullName(),
                a.getMentor().getMentorId(), a.getMentor().getUser().getFullName(),
                a.getPhase().getPhaseId(), a.getPhase().getPhaseName(),
                a.getAssignedDate(), a.getStatus().name()
        );
    }
}