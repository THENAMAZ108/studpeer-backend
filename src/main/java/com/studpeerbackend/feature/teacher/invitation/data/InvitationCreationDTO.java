package com.studpeerbackend.feature.teacher.invitation.data;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class InvitationCreationDTO {

    private UUID courseId;
    private UUID invitedBy;
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime expiresAt;
}
