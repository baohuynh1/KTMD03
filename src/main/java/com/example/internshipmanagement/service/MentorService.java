package com.example.internshipmanagement.service;

import com.example.internshipmanagement.dto.request.CreateMentorRequest;
import com.example.internshipmanagement.dto.request.UpdateMentorRequest;
import com.example.internshipmanagement.dto.response.MentorResponse;
import com.example.internshipmanagement.entity.Mentor;
import com.example.internshipmanagement.entity.Role;
import com.example.internshipmanagement.entity.User;
import com.example.internshipmanagement.exception.ApiException;
import com.example.internshipmanagement.repository.MentorRepository;
import com.example.internshipmanagement.repository.UserRepository;
import com.example.internshipmanagement.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MentorService {

    private final MentorRepository mentorRepository;
    private final UserRepository userRepository;

    public MentorService(MentorRepository mentorRepository, UserRepository userRepository) {
        this.mentorRepository = mentorRepository;
        this.userRepository = userRepository;
    }

    public List<MentorResponse> getAllMentors() {
        return mentorRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public MentorResponse getMentorById(Long mentorId, AuthenticatedUser currentUser) {
        Mentor mentor = findMentorOrThrow(mentorId);

        boolean isSelf = currentUser.role().equals("MENTOR")
                && currentUser.userId().equals(mentorId);
        boolean isAdmin = currentUser.role().equals("ADMIN");
        boolean isStudent = currentUser.role().equals("STUDENT");

        if (!isSelf && !isAdmin && !isStudent) {
            throw new ApiException(403, "ACCESS_DENIED", "Không đủ quyền xem giáo viên này");
        }

        return mapToResponse(mentor);
    }

    public MentorResponse createMentor(CreateMentorRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy người dùng với ID: " + request.getUserId()));

        if (user.getRole() != Role.MENTOR) {
            throw new ApiException(400, "INVALID_INPUT_DATA",
                    "Người dùng này không có vai trò MENTOR");
        }

        if (mentorRepository.existsById(user.getUserId())) {
            throw new ApiException(400, "DUPLICATE_RESOURCE",
                    "Người dùng này đã có hồ sơ giáo viên");
        }

        Mentor mentor = new Mentor();
        mentor.setUser(user);
        mentor.setDepartment(request.getDepartment());
        mentor.setAcademicRank(request.getAcademicRank());

        Mentor saved = mentorRepository.save(mentor);
        return mapToResponse(saved);
    }

    public MentorResponse updateMentor(Long mentorId, UpdateMentorRequest request,
                                       AuthenticatedUser currentUser) {
        Mentor mentor = findMentorOrThrow(mentorId);

        boolean isSelf = currentUser.role().equals("MENTOR")
                && currentUser.userId().equals(mentorId);
        boolean isAdmin = currentUser.role().equals("ADMIN");

        if (!isSelf && !isAdmin) {
            throw new ApiException(403, "ACCESS_DENIED", "Không đủ quyền sửa giáo viên này");
        }

        mentor.setDepartment(request.getDepartment());
        mentor.setAcademicRank(request.getAcademicRank());

        Mentor saved = mentorRepository.save(mentor);
        return mapToResponse(saved);
    }

    private Mentor findMentorOrThrow(Long mentorId) {
        return mentorRepository.findById(mentorId)
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy giáo viên với ID: " + mentorId));
    }

    private MentorResponse mapToResponse(Mentor mentor) {
        User user = mentor.getUser();
        return new MentorResponse(
                mentor.getMentorId(), user.getUsername(), user.getFullName(),
                user.getEmail(), mentor.getDepartment(), mentor.getAcademicRank()
        );
    }
}
