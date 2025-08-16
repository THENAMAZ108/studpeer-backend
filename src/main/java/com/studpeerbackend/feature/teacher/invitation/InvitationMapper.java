// InvitationMapper.java
package com.studpeerbackend.feature.teacher.invitation;

import com.studpeerbackend.db.entity.InvitationEntity;
import com.studpeerbackend.feature.teacher.invitation.data.InvitationCreationDTO;
import com.studpeerbackend.feature.teacher.invitation.data.InvitationCreationRequest;
import com.studpeerbackend.feature.teacher.invitation.data.InvitationCreationResponse;
import lombok.experimental.UtilityClass;

import java.time.LocalDateTime;
import java.util.UUID;

@UtilityClass
public class InvitationMapper {

    public InvitationCreationDTO toCreationDTO(InvitationCreationRequest req,
                                               UUID teacherId,
                                               LocalDateTime now,
                                               LocalDateTime expiresAt) {
        return InvitationCreationDTO.builder()
                .courseId(req.getCourseId())
                .invitedBy(teacherId)
                .email(req.getEmail())
                .createdAt(now)
                .updatedAt(now)
                .expiresAt(expiresAt)
                .build();
    }

    public InvitationCreationResponse toResponse(InvitationEntity entity) {
        return InvitationCreationResponse.builder()
                .id(entity.getId())
                .courseId(entity.getCourseId())
                .invitedBy(entity.getInvitedBy())
                .email(entity.getEmail())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .expiresAt(entity.getExpiresAt())
                .build();
    }
}
