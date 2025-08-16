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
    public InvitationCreationResponse createInvitation(InvitationCreationRequest request,
                                                       Authentication authentication) {
        var courseId = request.getCourseId();
        var invitee = request.getEmail();
        var teacherEmail = authentication.getName();

        var teacherId = commonDAO.findTeacherIdByEmail(teacherEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        ensureCourseOwnedByTeacher(courseId, teacherId);
        ensureInviteeIsNotTeacher(invitee);
        ensureInviteeNotAlreadyParticipant(courseId, invitee);

        // 1) Проверяем, есть ли активное приглашение
        if (invitationDAO.findActiveInvitation(courseId, invitee).isPresent()) {
            throw new BusinessException(ErrorCode.INVITATION_ALREADY_EXISTS_ACTIVE);
        }

        // 2) Если активного нет, но есть хоть одна запись — реактивируем
        var anyInvite = invitationDAO.findAnyInvitation(courseId, invitee);
        InvitationEntity resultEntity;
        if (anyInvite.isPresent()) {
            resultEntity = reactivate(anyInvite.get().getId());
        } else {
            // 3) Иначе создаём новое приглашение
            resultEntity = createNew(request, teacherId);
        }

        return InvitationMapper.toResponse(resultEntity);
    }

    private void ensureCourseOwnedByTeacher(UUID courseId, UUID teacherId) {
        boolean owned = commonDAO.isCourseOwnedByTeacher(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owned) {
            throw new BusinessException(ErrorCode.USER_NOT_TEACHER);
        }
    }

    private void ensureInviteeIsNotTeacher(String email) {
        commonDAO.findTeacherIdByEmail(email).ifPresent(t -> {
            throw new BusinessException(ErrorCode.EMAIL_BELONGS_TO_TEACHER);
        });
    }

    private void ensureInviteeNotAlreadyParticipant(UUID courseId, String email) {
        commonDAO.findUserIdByEmail(email).ifPresent(userId -> {
            boolean enrolled = commonDAO.isUserEnrolledInCourse(courseId, userId);
            if (enrolled) {
                throw new BusinessException(ErrorCode.ALREADY_ENROLLED);
            }
        });
    }

    private InvitationEntity createNew(InvitationCreationRequest req, UUID teacherId) {
        var now = LocalDateTime.now();
        var dto = InvitationMapper.toCreationDTO(req, teacherId, now, now.plusDays(INVITE_TTL_DAYS));

        var id = invitationDAO.insertInvitation(dto);
        return invitationDAO.findInvitationById(id)
                .orElseThrow(() -> new RuntimeException("Error creating invitation"));
    }

    private InvitationEntity reactivate(UUID invitationId) {
        var now = LocalDateTime.now();
        var newExpiry = now.plusDays(INVITE_TTL_DAYS);

        invitationDAO.updateInvitation(invitationId, now, newExpiry);
        return invitationDAO.findInvitationById(invitationId)
                .orElseThrow(() -> new RuntimeException("Error reactivating invitation"));
    }
}
