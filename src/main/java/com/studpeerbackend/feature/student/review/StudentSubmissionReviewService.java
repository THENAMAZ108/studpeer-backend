package com.studpeerbackend.feature.student.review;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.db.entity.AssignmentEntity;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.student.review.data.StudentReviewOverviewResponse;
import com.studpeerbackend.feature.student.review.data.StudentReviewRequest;
import com.studpeerbackend.feature.student.review.data.StudentReviewResponse;
import com.studpeerbackend.feature.teacher.assignment.retrieval.AssignmentRetrievalDAO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentSubmissionReviewService {

    private final CommonDAO commonDAO;
    private final AssignmentRetrievalDAO assignmentDAO;
    private final StudentSubmissionReviewDAO reviewDAO;

    @Transactional(readOnly = true)
    public List<StudentReviewOverviewResponse> listMyReviews(
            UUID courseId,
            UUID assignmentId,
            String studentEmail
    ) {
        UUID reviewerId = findReviewerId(studentEmail);
        ensureEnrolled(courseId, reviewerId);

        AssignmentEntity assignment = fetchAssignment(courseId, assignmentId);
        ensureReviewStage(assignment);
        ensureBeforeReviewDeadline(assignment);

        return reviewDAO.findAssignedReviews(assignmentId, reviewerId);
    }

    @Transactional
    public StudentReviewResponse submitReview(
            UUID courseId,
            UUID assignmentId,
            UUID submissionId,
            String studentEmail,
            StudentReviewRequest request
    ) {
        UUID reviewerId = findReviewerId(studentEmail);
        ensureEnrolled(courseId, reviewerId);

        AssignmentEntity assignment = fetchAssignment(courseId, assignmentId);
        ensureReviewStage(assignment);
        ensureBeforeReviewDeadline(assignment);

        ensureReviewAssigned(assignmentId, submissionId, reviewerId);
        validateReviewInput(request);

        reviewDAO.updateReview(assignmentId, submissionId, reviewerId, request);
        return reviewDAO
                .findOneReview(assignmentId, submissionId, reviewerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_NOT_FOUND));
    }

    private UUID findReviewerId(String email) {
        return commonDAO
                .findStudentIdByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private void ensureEnrolled(UUID courseId, UUID studentId) {
        boolean enrolled = commonDAO
                .isStudentEnrolledInCourse(courseId, studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!enrolled) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_ENROLLED);
        }
    }

    private AssignmentEntity fetchAssignment(UUID courseId, UUID assignmentId) {
        return assignmentDAO
                .getByCourseAndAssignment(courseId, assignmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND));
    }

    private void ensureReviewStage(AssignmentEntity assignment) {
        if (!"REVIEW".equals(assignment.getStage())) {
            throw new BusinessException(ErrorCode.ASSIGNMENT_NOT_IN_REVIEW_STAGE);
        }
    }

    private void ensureBeforeReviewDeadline(AssignmentEntity assignment) {
        if (LocalDateTime.now().isAfter(assignment.getReviewDeadline())) {
            throw new BusinessException(ErrorCode.REVIEW_DEADLINE_PASSED);
        }
    }

    private void ensureReviewAssigned(
            UUID assignmentId,
            UUID submissionId,
            UUID reviewerId
    ) {
        boolean assigned = reviewDAO
                .findOneReview(assignmentId, submissionId, reviewerId)
                .isPresent();
        if (!assigned) {
            throw new BusinessException(ErrorCode.REVIEW_NOT_ASSIGNED);
        }
    }

    private void validateReviewInput(StudentReviewRequest request) {
        if (request.getGrade() == null ||
                request.getComment() == null ||
                request.getComment().isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_REVIEW_INPUT);
        }
    }
}
