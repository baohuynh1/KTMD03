package com.example.internshipmanagement.service;

import com.example.internshipmanagement.dto.request.CreateResultRequest;
import com.example.internshipmanagement.dto.request.UpdateResultRequest;
import com.example.internshipmanagement.dto.response.ResultResponse;
import com.example.internshipmanagement.entity.*;
import com.example.internshipmanagement.exception.ApiException;
import com.example.internshipmanagement.repository.*;
import com.example.internshipmanagement.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ResultService {

    private final AssessmentResultRepository resultRepository;
    private final InternshipAssignmentRepository assignmentRepository;
    private final AssessmentRoundRepository roundRepository;
    private final EvaluationCriteriaRepository criteriaRepository;
    private final UserRepository userRepository;

    public ResultService(AssessmentResultRepository resultRepository,
                         InternshipAssignmentRepository assignmentRepository,
                         AssessmentRoundRepository roundRepository,
                         EvaluationCriteriaRepository criteriaRepository,
                         UserRepository userRepository) {
        this.resultRepository = resultRepository;
        this.assignmentRepository = assignmentRepository;
        this.roundRepository = roundRepository;
        this.criteriaRepository = criteriaRepository;
        this.userRepository = userRepository;
    }

    public List<ResultResponse> getAllResults(AuthenticatedUser currentUser) {
        List<AssessmentResult> results = switch (currentUser.role()) {
            case "ADMIN" -> resultRepository.findAll();
            case "MENTOR" -> resultRepository.findByAssignment_Mentor_MentorId(currentUser.userId());
            case "STUDENT" -> resultRepository.findByAssignment_Student_StudentId(currentUser.userId());
            default -> throw new ApiException(403, "ACCESS_DENIED", "Vai trò không hợp lệ");
        };

        return results.stream().map(this::mapToResponse).toList();
    }

    public ResultResponse createResult(CreateResultRequest request, AuthenticatedUser currentUser) {
        InternshipAssignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy phân công thực tập với ID: " + request.getAssignmentId()));

        // Chỉ MENTOR được phân công đúng sinh viên này mới được chấm điểm
        if (!assignment.getMentor().getMentorId().equals(currentUser.userId())) {
            throw new ApiException(403, "ACCESS_DENIED",
                    "Bạn không được phân công hướng dẫn sinh viên này");
        }

        AssessmentRound round = roundRepository.findById(request.getRoundId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy đợt đánh giá với ID: " + request.getRoundId()));

        EvaluationCriteria criteria = criteriaRepository.findById(request.getCriterionId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy tiêu chí đánh giá với ID: " + request.getCriterionId()));

        if (resultRepository.findByAssignment_AssignmentIdAndRound_RoundIdAndCriterion_CriterionId(
                request.getAssignmentId(), request.getRoundId(), request.getCriterionId()).isPresent()) {
            throw new ApiException(400, "DUPLICATE_RESOURCE",
                    "Tiêu chí này trong đợt đánh giá đã được chấm điểm cho phân công này");
        }

        User evaluator = userRepository.findById(currentUser.userId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND", "Không tìm thấy người dùng"));

        AssessmentResult result = new AssessmentResult();
        result.setAssignment(assignment);
        result.setRound(round);
        result.setCriterion(criteria);
        result.setScore(request.getScore());
        result.setComments(request.getComments());
        result.setEvaluatedBy(evaluator);

        return mapToResponse(resultRepository.save(result));
    }

    public ResultResponse updateResult(Long resultId, UpdateResultRequest request,
                                       AuthenticatedUser currentUser) {
        AssessmentResult result = findOrThrow(resultId);

        // Chỉ chính MENTOR đã tạo kết quả này mới được sửa
        if (!result.getEvaluatedBy().getUserId().equals(currentUser.userId())) {
            throw new ApiException(403, "ACCESS_DENIED",
                    "Bạn chỉ được sửa kết quả đánh giá do chính mình tạo");
        }

        result.setScore(request.getScore());
        result.setComments(request.getComments());

        return mapToResponse(resultRepository.save(result));
    }

    private AssessmentResult findOrThrow(Long resultId) {
        return resultRepository.findById(resultId)
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy kết quả đánh giá với ID: " + resultId));
    }

    private ResultResponse mapToResponse(AssessmentResult r) {
        return new ResultResponse(
                r.getResultId(), r.getAssignment().getAssignmentId(),
                r.getRound().getRoundId(), r.getCriterion().getCriterionId(),
                r.getCriterion().getCriterionName(), r.getScore(), r.getComments(),
                r.getEvaluatedBy().getUsername(), r.getEvaluationDate()
        );
    }
}