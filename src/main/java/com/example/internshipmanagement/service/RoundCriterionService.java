package com.example.internshipmanagement.service;

import com.example.internshipmanagement.dto.request.RoundCriterionRequest;
import com.example.internshipmanagement.dto.request.UpdateWeightRequest;
import com.example.internshipmanagement.dto.response.RoundCriterionResponse;
import com.example.internshipmanagement.entity.AssessmentRound;
import com.example.internshipmanagement.entity.EvaluationCriteria;
import com.example.internshipmanagement.entity.RoundCriterion;
import com.example.internshipmanagement.exception.ApiException;
import com.example.internshipmanagement.repository.AssessmentRoundRepository;
import com.example.internshipmanagement.repository.EvaluationCriteriaRepository;
import com.example.internshipmanagement.repository.RoundCriterionRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RoundCriterionService {

    private final RoundCriterionRepository roundCriterionRepository;
    private final AssessmentRoundRepository roundRepository;
    private final EvaluationCriteriaRepository criteriaRepository;

    public RoundCriterionService(RoundCriterionRepository roundCriterionRepository,
                                 AssessmentRoundRepository roundRepository,
                                 EvaluationCriteriaRepository criteriaRepository) {
        this.roundCriterionRepository = roundCriterionRepository;
        this.roundRepository = roundRepository;
        this.criteriaRepository = criteriaRepository;
    }

    public List<RoundCriterionResponse> getByRound(Long roundId) {
        return roundCriterionRepository.findByRound_RoundId(roundId)
                .stream().map(this::mapToResponse).toList();
    }

    public RoundCriterionResponse getById(Long roundCriterionId) {
        return mapToResponse(findOrThrow(roundCriterionId));
    }

    public RoundCriterionResponse create(RoundCriterionRequest request) {
        AssessmentRound round = roundRepository.findById(request.getRoundId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy đợt đánh giá với ID: " + request.getRoundId()));

        EvaluationCriteria criteria = criteriaRepository.findById(request.getCriterionId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy tiêu chí đánh giá với ID: " + request.getCriterionId()));

        if (roundCriterionRepository.findByRound_RoundIdAndCriterion_CriterionId(
                request.getRoundId(), request.getCriterionId()).isPresent()) {
            throw new ApiException(400, "DUPLICATE_RESOURCE",
                    "Tiêu chí này đã được thêm vào đợt đánh giá này");
        }

        RoundCriterion rc = new RoundCriterion();
        rc.setRound(round);
        rc.setCriterion(criteria);
        rc.setWeight(request.getWeight());

        return mapToResponse(roundCriterionRepository.save(rc));
    }

    public RoundCriterionResponse updateWeight(Long roundCriterionId, UpdateWeightRequest request) {
        RoundCriterion rc = findOrThrow(roundCriterionId);
        rc.setWeight(request.getWeight());
        return mapToResponse(roundCriterionRepository.save(rc));
    }

    public void delete(Long roundCriterionId) {
        RoundCriterion rc = findOrThrow(roundCriterionId);
        roundCriterionRepository.delete(rc);
    }

    private RoundCriterion findOrThrow(Long roundCriterionId) {
        return roundCriterionRepository.findById(roundCriterionId)
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy bản ghi với ID: " + roundCriterionId));
    }

    private RoundCriterionResponse mapToResponse(RoundCriterion rc) {
        return new RoundCriterionResponse(
                rc.getRoundCriterionId(), rc.getRound().getRoundId(),
                rc.getCriterion().getCriterionId(), rc.getCriterion().getCriterionName(),
                rc.getWeight()
        );
    }
}