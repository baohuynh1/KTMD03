package com.example.internshipmanagement.dto.request;

import com.example.internshipmanagement.entity.AssignmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class UpdateAssignmentStatusRequest {

    @NotNull(message = "Trạng thái không được để trống")
    private AssignmentStatus status;
}