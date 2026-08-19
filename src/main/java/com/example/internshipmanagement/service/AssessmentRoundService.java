package com.example.internshipmanagement.service;

import com.example.internshipmanagement.dto.request.RoundRequest;
import com.example.internshipmanagement.dto.response.RoundResponse;
import com.example.internshipmanagement.entity.AssessmentRound;
import com.example.internshipmanagement.entity.InternshipPhase;
import com.example.internshipmanagement.exception.ApiException;
import com.example.internshipmanagement.repository.AssessmentRoundRepository;
import com.example.internshipmanagement.repository.InternshipPhaseRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AssessmentRoundService {

    private final AssessmentRoundRepository roundRepository;
    private final InternshipPhaseRepository phaseRepository;

    public AssessmentRoundService(AssessmentRoundRepository roundRepository,
                                  InternshipPhaseRepository phaseRepository) {
        this.roundRepository = roundRepository;
        this.phaseRepository = phaseRepository;
    }

    public List<RoundResponse> getAllRounds(Long phaseId) {
        List<AssessmentRound> rounds = (phaseId != null)
                ? roundRepository.findByPhase_PhaseId(phaseId)
                : roundRepository.findAll();

        return rounds.stream().map(this::mapToResponse).toList();
    }

    public RoundResponse getRoundById(Long roundId) {
        return mapToResponse(findRoundOrThrow(roundId));
    }

    public RoundResponse createRound(RoundRequest request) {
        InternshipPhase phase = phaseRepository.findById(request.getPhaseId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy giai đoạn thực tập với ID: " + request.getPhaseId()));

        validateDateRange(request);

        AssessmentRound round = new AssessmentRound();
        round.setPhase(phase);
        round.setRoundName(request.getRoundName());
        round.setStartDate(request.getStartDate());
        round.setEndDate(request.getEndDate());
        round.setDescription(request.getDescription());
        round.setIsActive(true);

        return mapToResponse(roundRepository.save(round));
    }

    public RoundResponse updateRound(Long roundId, RoundRequest request) {
        AssessmentRound round = findRoundOrThrow(roundId);

        InternshipPhase phase = phaseRepository.findById(request.getPhaseId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy giai đoạn thực tập với ID: " + request.getPhaseId()));

        validateDateRange(request);

        round.setPhase(phase);
        round.setRoundName(request.getRoundName());
        round.setStartDate(request.getStartDate());
        round.setEndDate(request.getEndDate());
        round.setDescription(request.getDescription());

        return mapToResponse(roundRepository.save(round));
    }

    public void deleteRound(Long roundId) {
        AssessmentRound round = findRoundOrThrow(roundId);
        roundRepository.delete(round);
    }

    private void validateDateRange(RoundRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new ApiException(400, "INVALID_INPUT_DATA",
                    "Ngày kết thúc phải sau ngày bắt đầu");
        }
    }

    private AssessmentRound findRoundOrThrow(Long roundId) {
        return roundRepository.findById(roundId)
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy đợt đánh giá với ID: " + roundId));
    }

    private RoundResponse mapToResponse(AssessmentRound round) {
        return new RoundResponse(
                round.getRoundId(), round.getPhase().getPhaseId(), round.getPhase().getPhaseName(),
                round.getRoundName(), round.getStartDate(), round.getEndDate(),
                round.getDescription(), round.getIsActive()
        );
    }
}