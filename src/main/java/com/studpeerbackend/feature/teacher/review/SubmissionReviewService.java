package com.studpeerbackend.feature.teacher.review;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.assignment.retrieval.AssignmentRetrievalDAO;
import com.studpeerbackend.feature.teacher.review.data.ReviewForSubmissionResponse;
import com.studpeerbackend.feature.teacher.review.data.SubmissionWithReviewsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubmissionReviewService {

    private final CommonDAO commonDAO;
    private final AssignmentRetrievalDAO assignmentDAO;
    private final SubmissionReviewDAO submissionDAO;

    @Transactional(readOnly = true)
    public List<SubmissionWithReviewsResponse> listSubmissionsWithReviews(
            UUID courseId,
            UUID assignmentId,
            String teacherEmail
    ) {
        var teacherId = commonDAO.findUserIdByEmail(teacherEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        boolean owns = commonDAO.isCourseOwnedByUser(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owns) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }

        var assignment = assignmentDAO
                .getByCourseAndAssignment(courseId, assignmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND));

        List<SubmissionWithReviewsResponse> submissions =
                submissionDAO.findAllSubmissions(assignment.getId());

        List<ReviewForSubmissionResponse> allReviews =
                submissionDAO.findAllReviews(assignment.getId());

        Map<UUID, List<ReviewForSubmissionResponse>> reviewsBySubmission =
                allReviews.stream()
                        .collect(Collectors.groupingBy(ReviewForSubmissionResponse::getSubmissionStudentId));

        submissions.forEach(sub ->
                sub.setReviews(
                        reviewsBySubmission.getOrDefault(sub.getSubmissionStudentId(), Collections.emptyList())
                )
        );

        return submissions;
    }
}