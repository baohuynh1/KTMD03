package com.example.internshipmanagement.service;

import com.example.internshipmanagement.dto.request.CriteriaRequest;
import com.example.internshipmanagement.dto.response.CriteriaResponse;
import com.example.internshipmanagement.entity.EvaluationCriteria;
import com.example.internshipmanagement.exception.ApiException;
import com.example.internshipmanagement.repository.EvaluationCriteriaRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CriteriaService {

    private final EvaluationCriteriaRepository criteriaRepository;

    public CriteriaService(EvaluationCriteriaRepository criteriaRepository) {
        this.criteriaRepository = criteriaRepository;
    }

    public List<CriteriaResponse> getAllCriteria() {
        return criteriaRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public CriteriaResponse getCriteriaById(Long criterionId) {
        return mapToResponse(findCriteriaOrThrow(criterionId));
    }

    public CriteriaResponse createCriteria(CriteriaRequest request) {
        if (criteriaRepository.findByCriterionName(request.getCriterionName()).isPresent()) {
            throw new ApiException(400, "DUPLICATE_RESOURCE", "Tên tiêu chí đã tồn tại");
        }

        EvaluationCriteria criteria = new EvaluationCriteria();
        criteria.setCriterionName(request.getCriterionName());
        criteria.setDescription(request.getDescription());
        criteria.setMaxScore(request.getMaxScore());

        return mapToResponse(criteriaRepository.save(criteria));
    }

    public CriteriaResponse updateCriteria(Long criterionId, CriteriaRequest request) {
        EvaluationCriteria criteria = findCriteriaOrThrow(criterionId);

        criteria.setCriterionName(request.getCriterionName());
        criteria.setDescription(request.getDescription());
        criteria.setMaxScore(request.getMaxScore());

        return mapToResponse(criteriaRepository.save(criteria));
    }

    public void deleteCriteria(Long criterionId) {
        EvaluationCriteria criteria = findCriteriaOrThrow(criterionId);
        criteriaRepository.delete(criteria);
    }

    private EvaluationCriteria findCriteriaOrThrow(Long criterionId) {
        return criteriaRepository.findById(criterionId)
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy tiêu chí đánh giá với ID: " + criterionId));
    }

    private CriteriaResponse mapToResponse(EvaluationCriteria criteria) {
        return new CriteriaResponse(criteria.getCriterionId(), criteria.getCriterionName(),
                criteria.getDescription(), criteria.getMaxScore());
    }
}