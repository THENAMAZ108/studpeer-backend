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
                .fullName(req.getFullName())
                .educationalProgram(req.getEducationalProgram())
                .course(req.getCourse())
                .groupName(req.getGroupName())
                .createdAt(now)
                .updatedAt(now)
                .expiresAt(expiresAt)
                .build();
    }

    public InvitationCreationResponse toResponse(InvitationEntity ent) {
        return InvitationCreationResponse.builder()
                .id(ent.getId())
                .courseId(ent.getCourseId())
                .invitedBy(ent.getInvitedBy())
                .email(ent.getEmail())
                .status(ent.getStatus())
                .fullName(ent.getFullName())
                .educationalProgram(ent.getEducationalProgram())
                .course(ent.getCourse())
                .groupName(ent.getGroupName())
                .createdAt(ent.getCreatedAt())
                .updatedAt(ent.getUpdatedAt())
                .expiresAt(ent.getExpiresAt())
                .build();
    }
}
