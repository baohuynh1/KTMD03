package com.example.internshipmanagement.service;

import com.example.internshipmanagement.dto.request.PhaseRequest;
import com.example.internshipmanagement.dto.response.PhaseResponse;
import com.example.internshipmanagement.entity.InternshipPhase;
import com.example.internshipmanagement.exception.ApiException;
import com.example.internshipmanagement.repository.InternshipPhaseRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PhaseService {

    private final InternshipPhaseRepository phaseRepository;

    public PhaseService(InternshipPhaseRepository phaseRepository) {
        this.phaseRepository = phaseRepository;
    }

    public List<PhaseResponse> getAllPhases() {
        return phaseRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public PhaseResponse getPhaseById(Long phaseId) {
        return mapToResponse(findPhaseOrThrow(phaseId));
    }

    public PhaseResponse createPhase(PhaseRequest request) {
        if (phaseRepository.findByPhaseName(request.getPhaseName()).isPresent()) {
            throw new ApiException(400, "DUPLICATE_RESOURCE", "Tên giai đoạn đã tồn tại");
        }
        validateDateRange(request);

        InternshipPhase phase = new InternshipPhase();
        phase.setPhaseName(request.getPhaseName());
        phase.setStartDate(request.getStartDate());
        phase.setEndDate(request.getEndDate());
        phase.setDescription(request.getDescription());

        return mapToResponse(phaseRepository.save(phase));
    }

    public PhaseResponse updatePhase(Long phaseId, PhaseRequest request) {
        InternshipPhase phase = findPhaseOrThrow(phaseId);
        validateDateRange(request);

        phase.setPhaseName(request.getPhaseName());
        phase.setStartDate(request.getStartDate());
        phase.setEndDate(request.getEndDate());
        phase.setDescription(request.getDescription());

        return mapToResponse(phaseRepository.save(phase));
    }

    public void deletePhase(Long phaseId) {
        InternshipPhase phase = findPhaseOrThrow(phaseId);
        phaseRepository.delete(phase);
    }

    private void validateDateRange(PhaseRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new ApiException(400, "INVALID_INPUT_DATA",
                    "Ngày kết thúc phải sau ngày bắt đầu");
        }
    }

    private InternshipPhase findPhaseOrThrow(Long phaseId) {
        return phaseRepository.findById(phaseId)
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy giai đoạn thực tập với ID: " + phaseId));
    }

    private PhaseResponse mapToResponse(InternshipPhase phase) {
        return new PhaseResponse(phase.getPhaseId(), phase.getPhaseName(),
                phase.getStartDate(), phase.getEndDate(), phase.getDescription());
    }
}