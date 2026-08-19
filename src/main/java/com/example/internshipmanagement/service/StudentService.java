package com.example.internshipmanagement.service;

import com.example.internshipmanagement.dto.request.CreateStudentRequest;
import com.example.internshipmanagement.dto.request.UpdateStudentRequest;
import com.example.internshipmanagement.dto.response.StudentResponse;
import com.example.internshipmanagement.entity.Role;
import com.example.internshipmanagement.entity.Student;
import com.example.internshipmanagement.entity.User;
import com.example.internshipmanagement.exception.ApiException;
import com.example.internshipmanagement.repository.InternshipAssignmentRepository;
import com.example.internshipmanagement.repository.StudentRepository;
import com.example.internshipmanagement.repository.UserRepository;
import com.example.internshipmanagement.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final InternshipAssignmentRepository assignmentRepository;

    public StudentService(StudentRepository studentRepository, UserRepository userRepository,
                          InternshipAssignmentRepository assignmentRepository) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public List<StudentResponse> getAllStudents(AuthenticatedUser currentUser) {
        List<Student> students = currentUser.role().equals("MENTOR")
                ? studentRepository.findAll().stream()
                .filter(s -> assignmentRepository.existsByMentor_MentorIdAndStudent_StudentId(
                        currentUser.userId(), s.getStudentId()))
                .toList()
                : studentRepository.findAll();

        return students.stream().map(this::mapToResponse).toList();
    }

    public StudentResponse getStudentById(Long studentId, AuthenticatedUser currentUser) {
        Student student = findStudentOrThrow(studentId);

        boolean isSelf = currentUser.role().equals("STUDENT")
                && currentUser.userId().equals(studentId);
        boolean isAdmin = currentUser.role().equals("ADMIN");
        boolean isMentor = currentUser.role().equals("MENTOR");

        if (!isSelf && !isAdmin && !isMentor) {
            throw new ApiException(403, "ACCESS_DENIED", "Không đủ quyền xem sinh viên này");
        }

        return mapToResponse(student);
    }

    public StudentResponse createStudent(CreateStudentRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy người dùng với ID: " + request.getUserId()));

        if (user.getRole() != Role.STUDENT) {
            throw new ApiException(400, "INVALID_INPUT_DATA",
                    "Người dùng này không có vai trò STUDENT");
        }

        if (studentRepository.existsById(user.getUserId())) {
            throw new ApiException(400, "DUPLICATE_RESOURCE",
                    "Người dùng này đã có hồ sơ sinh viên");
        }

        if (studentRepository.findByStudentCode(request.getStudentCode()).isPresent()) {
            throw new ApiException(400, "DUPLICATE_RESOURCE", "Mã sinh viên đã tồn tại");
        }

        Student student = new Student();
        student.setUser(user);
        student.setStudentCode(request.getStudentCode());
        student.setMajor(request.getMajor());
        student.setStudentClass(request.getStudentClass());
        student.setDateOfBirth(request.getDateOfBirth());
        student.setAddress(request.getAddress());

        Student saved = studentRepository.save(student);
        return mapToResponse(saved);
    }

    public StudentResponse updateStudent(Long studentId, UpdateStudentRequest request,
                                         AuthenticatedUser currentUser) {
        Student student = findStudentOrThrow(studentId);

        boolean isSelf = currentUser.role().equals("STUDENT")
                && currentUser.userId().equals(studentId);
        boolean isAdmin = currentUser.role().equals("ADMIN");

        if (!isSelf && !isAdmin) {
            throw new ApiException(403, "ACCESS_DENIED", "Không đủ quyền sửa sinh viên này");
        }

        student.setMajor(request.getMajor());
        student.setStudentClass(request.getStudentClass());
        student.setDateOfBirth(request.getDateOfBirth());
        student.setAddress(request.getAddress());

        Student saved = studentRepository.save(student);
        return mapToResponse(saved);
    }

    private Student findStudentOrThrow(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(404, "RESOURCE_NOT_FOUND",
                        "Không tìm thấy sinh viên với ID: " + studentId));
    }

    private StudentResponse mapToResponse(Student student) {
        User user = student.getUser();
        return new StudentResponse(
                student.getStudentId(), user.getUsername(), user.getFullName(), user.getEmail(),
                student.getStudentCode(), student.getMajor(), student.getStudentClass(),
                student.getDateOfBirth(), student.getAddress()
        );
    }
}