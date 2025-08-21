package com.studpeerbackend.feature.teacher.course.participant;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.common.data.UserIdAndEmail;
import com.studpeerbackend.common.data.UserProfile;
import com.studpeerbackend.db.entity.InvitationEntity;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.course.participant.data.CourseParticipantResponseDTO;
import com.studpeerbackend.feature.teacher.invitation.InvitationDAO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class CourseParticipantService {

    private final CommonDAO commonDAO;
    private final InvitationDAO invitationDAO;
    private final CourseParticipantDAO participantDAO;

    public List<CourseParticipantResponseDTO> listStudents(UUID courseId, String teacherEmail) {

        var teacherId = commonDAO.findTeacherIdByEmail(teacherEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        ensureCourseOwnedByUser(courseId, teacherId);

        var enrolledUsers = participantDAO.findStudentsByCourse(courseId);
        Map<String, UUID> enrolledMap = enrolledUsers.stream()
                .collect(Collectors.toMap(UserIdAndEmail::getEmail, UserIdAndEmail::getId));

        List<InvitationEntity> invitesNotAccepted =
                invitationDAO.findInvitationsNotAcceptedByCourse(courseId);

        Set<String> reInvitableEmails = invitesNotAccepted.stream()
                .filter(inv -> "EXPIRED".equals(inv.getStatus()) || "DENIED".equals(inv.getStatus()))
                .map(InvitationEntity::getEmail)
                .collect(Collectors.toSet());

        Set<String> emails = Stream.concat(
                        enrolledMap.keySet().stream(),
                        invitesNotAccepted.stream().map(InvitationEntity::getEmail)
                )
                .collect(Collectors.toSet());

        List<UserProfile> profiles = commonDAO.findFullNamesByEmails(emails);
        Map<String, String> nameMap = profiles.stream()
                .collect(Collectors.toMap(UserProfile::getEmail, UserProfile::getFullName));

        List<UserIdAndEmail> idDtos = commonDAO.findUserIdsByEmails(emails);
        Map<String, UUID> idMap = idDtos.stream()
                .collect(Collectors.toMap(UserIdAndEmail::getEmail, UserIdAndEmail::getId));

        return emails.stream()
                .map(email -> {
                    boolean isEnrolled = enrolledMap.containsKey(email);
                    boolean canInvite = !isEnrolled && reInvitableEmails.contains(email);

                    UUID userId = isEnrolled
                            ? enrolledMap.get(email)
                            : idMap.get(email);

                    return CourseParticipantResponseDTO.builder()
                            .userId(userId)
                            .email(email)
                            .fullName(nameMap.get(email))
                            .enrolled(isEnrolled)
                            .canInvite(canInvite)
                            .build();
                })
                .sorted(Comparator
                        .comparing(CourseParticipantResponseDTO::isEnrolled).reversed()
                        .thenComparing(dto -> {
                            var fn = dto.getFullName();
                            return fn != null ? fn : dto.getEmail();
                        })
                )
                .collect(Collectors.toList());
    }

    private void ensureCourseOwnedByUser(UUID courseId, UUID teacherId) {
        boolean owned = commonDAO.isCourseOwnedByUser(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owned) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }
    }
}
