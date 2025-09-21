package com.studpeerbackend.feature.teacher.invitation;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.db.entity.InvitationEntity;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.invitation.data.InvitationCreationRequest;
import com.studpeerbackend.feature.teacher.invitation.data.InvitationCreationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InvitationService {

    private static final long INVITE_TTL_DAYS = 7;

    private final CommonDAO commonDAO;
    private final InvitationDAO invitationDAO;

    @Transactional
    public InvitationEntity createInvitationInternal(
            UUID courseId,
            InvitationCreationRequest req,
            UUID teacherId
    ) {
        ensureCourseOwnedByUser(courseId, teacherId);
        ensureInviteeIsNotTeacher(req.getEmail());
        ensureInviteeNotAlreadyParticipant(courseId, req.getEmail());
        invitationDAO.findActiveInvitation(courseId, req.getEmail())
                .ifPresent(i -> {
                    throw new BusinessException(ErrorCode.INVITATION_ALREADY_EXISTS_ACTIVE);
                });

        var any = invitationDAO.findAnyInvitation(courseId, req.getEmail());
        return any
                .map(inv -> reactivate(inv.getId()))
                .orElseGet(() -> createNew(req, teacherId));
    }

    @Transactional
    public InvitationCreationResponse createInvitation(
            InvitationCreationRequest request,
            Authentication authentication
    ) {
        UUID teacherId = commonDAO.findTeacherIdByEmail(authentication.getName())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        InvitationEntity entity = createInvitationInternal(
                request.getCourseId(),
                request,
                teacherId
        );
        return InvitationMapper.toResponse(entity);
    }

    private void ensureCourseOwnedByUser(UUID courseId, UUID teacherId) {
        boolean owned = commonDAO.isCourseOwnedByUser(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owned) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }
    }

    private void ensureInviteeIsNotTeacher(String email) {
        commonDAO.findTeacherIdByEmail(email)
                .ifPresent(i -> {
                    throw new BusinessException(ErrorCode.EMAIL_BELONGS_TO_TEACHER);
                });
    }

    private void ensureInviteeNotAlreadyParticipant(UUID courseId, String email) {
        commonDAO.findUserIdByEmail(email).ifPresent(userId -> {
            boolean enrolled = commonDAO.isStudentEnrolledInCourse(courseId, userId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
            if (enrolled) {
                throw new BusinessException(ErrorCode.ALREADY_ENROLLED);
            }
        });
    }

    private InvitationEntity createNew(
            InvitationCreationRequest req,
            UUID teacherId
    ) {
        LocalDateTime now = LocalDateTime.now();
        var dto = InvitationMapper.toCreationDTO(
                req, teacherId, now, now.plusDays(INVITE_TTL_DAYS)
        );
        UUID id = invitationDAO.insertInvitation(dto);
        return invitationDAO.findInvitationById(id)
                .orElseThrow(() -> new RuntimeException("Error creating invitation"));
    }

    private InvitationEntity reactivate(UUID invitationId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expires = now.plusDays(INVITE_TTL_DAYS);
        invitationDAO.updateInvitation(invitationId, now, expires);
        return invitationDAO.findInvitationById(invitationId)
                .orElseThrow(() -> new RuntimeException("Error reactivating invitation"));
    }
}
