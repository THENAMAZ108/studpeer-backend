package com.studpeerbackend.feature.student.invitation;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.student.invitation.data.ParticipantCreationDTO;
import com.studpeerbackend.feature.student.invitation.data.StudentInvitationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudentInvitationService {

    private final StudentInvitationDAO invitationDAO;
    private final CommonDAO commonDAO;

    public List<StudentInvitationResponse> getPendingInvitations(String studentEmail) {
        return invitationDAO.findPendingInvitations(studentEmail);
    }

    @Transactional
    public void responseInvitation(UUID invitationId,
                                   String studentEmail,
                                   boolean accept) {

        var invitation = invitationDAO
                .findPendingByIdAndEmail(invitationId, studentEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVITATION_NOT_FOUND));

        String newStatus = accept ? "ACCEPTED" : "DENIED";
        invitationDAO.updateStatus(invitationId, newStatus);

        if (accept) {
            var dto = new ParticipantCreationDTO();
            dto.setCourseId(invitation.getCourseId());
            dto.setUserId(lookupUserId(studentEmail));
            dto.setFullName(invitation.getFullName());
            dto.setEducationalProgram(invitation.getEducationalProgram());
            dto.setCourse(invitation.getCourse());
            dto.setGroupName(invitation.getGroupName());

            invitationDAO.insertParticipant(dto);
        }
    }

    private UUID lookupUserId(String email) {
        return commonDAO.findStudentIdByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }
}