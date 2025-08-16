package com.studpeerbackend.feature.teacher.invitation.data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class InvitationCreationRequest {

    @NotNull
    private UUID courseId;

    @NotEmpty
    @Email
    private String email;
}
