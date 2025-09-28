package com.studpeerbackend.feature.teacher.assignment.creation;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.assignment.creation.data.AssignmentCreationRequest;
import com.studpeerbackend.feature.teacher.assignment.creation.data.AssignmentCreationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssignmentCreationService {

    private final CommonDAO commonDAO;
    private final AssignmentCreationDAO assignmentCreationDAO;

    @Transactional
    public AssignmentCreationResponse createAssignment(
            UUID courseId,
            AssignmentCreationRequest request,
            String teacherEmail
    ) {
        var teacherId = commonDAO.findUserIdByEmail(teacherEmail)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", teacherEmail);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
        ensureCourseOwnedByUser(courseId, teacherId);
        validateTitleUniqueForCourse(request.getTitle(), courseId);
//        validateDeadlines(request.getSubmissionDeadline(), request.getReviewDeadline()); todo: убрать в настройку задания

        var creationDto = AssignmentCreationMapper.toCreationDto(request, teacherId, courseId);
        var assignmentEntity = assignmentCreationDAO.insertAssignment(creationDto);
        return AssignmentCreationMapper.toCreationResponse(assignmentEntity);
    }

    private void ensureCourseOwnedByUser(UUID courseId, UUID teacherId) {
        boolean owned = commonDAO.isCourseOwnedByUser(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owned) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }
    }

    private void validateTitleUniqueForCourse(String title, UUID courseId) {
        if (Boolean.TRUE.equals(assignmentCreationDAO.titleExistsForCourse(title, courseId))) {
            log.warn("Teacher already has an assignment for course titled '{}'", title);
            throw new BusinessException(ErrorCode.ASSIGNMENT_ALREADY_EXISTS);
        }
    }

    private void validateDeadlines(LocalDateTime submissionDeadline,
                                   LocalDateTime reviewDeadline) {
        LocalDateTime now = LocalDateTime.now();

        if (submissionDeadline == null || reviewDeadline == null) {
            throw new BusinessException(ErrorCode.INVALID_DEADLINE);
        }
        if (submissionDeadline.isBefore(now)) {
            throw new BusinessException(ErrorCode.DEADLINE_IN_PAST);
        }
        if (reviewDeadline.isBefore(now)) {
            throw new BusinessException(ErrorCode.DEADLINE_IN_PAST);
        }
        if (reviewDeadline.isBefore(submissionDeadline) || reviewDeadline.isEqual(submissionDeadline)) {
            throw new BusinessException(ErrorCode.INVALID_REVIEW_DEADLINE);
        }
    }
}
