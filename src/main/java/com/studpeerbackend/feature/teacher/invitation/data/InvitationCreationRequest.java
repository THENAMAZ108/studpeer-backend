package com.studpeerbackend.feature.teacher.invitation.data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.UUID;

@Data
public class InvitationCreationRequest {

    @NotNull
    private UUID courseId;

    @NotEmpty
    @Email
    private String email;

    @NotEmpty
    private String fullName;

    @NotEmpty
    private String educationalProgram;

    @NotNull
    @Positive
    private Integer course;

    private String groupName;
}
