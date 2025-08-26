package com.studpeerbackend.feature.teacher.course.participant;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.common.data.UserIdAndEmail;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.course.participant.data.CourseParticipantResponseDTO;
import com.studpeerbackend.feature.teacher.course.participant.data.StudentInfoDTO;
import com.studpeerbackend.feature.teacher.invitation.InvitationDAO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseParticipantService {

    private final CommonDAO commonDAO;
    private final InvitationDAO invitationDAO;
    private final CourseParticipantDAO participantDAO;

    public List<CourseParticipantResponseDTO> listStudents(
            UUID courseId,
            String teacherEmail
    ) {
        UUID teacherId = commonDAO.findTeacherIdByEmail(teacherEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        ensureCourseOwned(courseId, teacherId);

        List<StudentInfoDTO> enrolledDetails =
                participantDAO.findEnrolledDetails(courseId);
        Map<String, StudentInfoDTO> enrolledMap = enrolledDetails.stream()
                .collect(Collectors.toMap(StudentInfoDTO::getEmail, sd -> sd));

        List<UserIdAndEmail> enrolledIds =
                participantDAO.findStudentsByCourse(courseId);
        Map<String, UUID> enrolledIdMap = enrolledIds.stream()
                .collect(Collectors.toMap(UserIdAndEmail::getEmail, UserIdAndEmail::getId));

        List<StudentInfoDTO> invitedDetails =
                participantDAO.findInvitedDetails(courseId);
        Map<String, StudentInfoDTO> invitedMap = invitedDetails.stream()
                .collect(Collectors.toMap(StudentInfoDTO::getEmail, sd -> sd));

        Set<String> reInvitable = invitedDetails.stream()
                .filter(d -> "EXPIRED".equals(d.getStatus()) || "DENIED".equals(d.getStatus()))
                .map(StudentInfoDTO::getEmail)
                .collect(Collectors.toSet());

        // 5) Собираем общий список email
        Set<String> allEmails = new LinkedHashSet<>();
        allEmails.addAll(enrolledMap.keySet());
        allEmails.addAll(invitedMap.keySet());

        // 6) Формируем ответ
        return allEmails.stream()
                .map(email -> {
                    boolean isEnrolled = enrolledMap.containsKey(email);
                    boolean canInvite = !isEnrolled && reInvitable.contains(email);

                    StudentInfoDTO info = isEnrolled
                            ? enrolledMap.get(email)
                            : invitedMap.get(email);

                    UUID userId = isEnrolled
                            ? enrolledIdMap.get(email)
                            : commonDAO.findUserIdByEmail(email)
                            .orElse(null);

                    return CourseParticipantResponseDTO.builder()
                            .userId(userId)
                            .email(email)
                            .fullName(info.getFullName())
                            .educationalProgram(info.getEducationalProgram())
                            .course(info.getCourse())
                            .groupName(info.getGroupName())
                            .enrolled(isEnrolled)
                            .canInvite(canInvite)
                            .build();
                })
                .sorted(Comparator
                        .comparing(CourseParticipantResponseDTO::isEnrolled).reversed()
                        .thenComparing(dto ->
                                dto.getFullName() != null
                                        ? dto.getFullName()
                                        : dto.getEmail()
                        )
                )
                .collect(Collectors.toList());
    }

    private void ensureCourseOwned(UUID courseId, UUID teacherId) {
        boolean owned = commonDAO.isCourseOwnedByUser(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owned) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }
    }
}
