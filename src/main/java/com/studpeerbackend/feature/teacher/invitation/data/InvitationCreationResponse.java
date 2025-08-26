package com.studpeerbackend.feature.teacher.invitation.data;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class InvitationCreationResponse {

    private UUID id;
    private UUID courseId;
    private UUID invitedBy;
    private String email;
    private String status;

    private String fullName;
    private String educationalProgram;
    private Integer course;
    private String groupName;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime expiresAt;
}
