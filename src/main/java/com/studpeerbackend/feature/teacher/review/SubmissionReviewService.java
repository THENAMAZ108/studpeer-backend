package com.studpeerbackend.feature.teacher.review;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.assignment.retrieval.AssignmentRetrievalDAO;
import com.studpeerbackend.feature.teacher.review.data.ReviewCount;
import com.studpeerbackend.feature.teacher.review.data.ReviewForSubmissionResponse;
import com.studpeerbackend.feature.teacher.review.data.SubmissionWithReviewsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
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
        checkOwnership(courseId, teacherEmail);

        assignmentDAO.getByCourseAndAssignment(courseId, assignmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND));

        var subs = submissionDAO.findAllSubmissions(assignmentId);
        var allRevs = submissionDAO.findAllReviews(assignmentId);
        var bySub = allRevs.stream()
                .collect(Collectors.groupingBy(
                        ReviewForSubmissionResponse::getSubmissionStudentId));

        subs.forEach(s -> s.setReviews(
                bySub.getOrDefault(s.getSubmissionStudentId(), Collections.emptyList())
        ));
        return subs;
    }

    @Transactional
    public List<SubmissionWithReviewsResponse> allocateReviews(
            UUID courseId,
            UUID assignmentId,
            String teacherEmail
    ) {
        checkOwnership(courseId, teacherEmail);
        var assignment = assignmentDAO
                .getByCourseAndAssignment(courseId, assignmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND));

        if (assignment.getStage().equals("SUBMISSION")
                || assignment.getStage().equals("RESULT_OVERVIEW")) {
            throw new BusinessException(ErrorCode.ASSIGNMENT_NOT_IN_REVIEW_STAGE);
        }

        List<SubmissionWithReviewsResponse> subs = submissionDAO.findAllSubmissions(assignmentId);
        int S = subs.size();
        int k = assignment.getReviewsPerStudent();

        if (S < 2) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Недостаточно студентов (сдавших) S=" + S);
        }
        if (k < 1 || k > S - 1) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "reviewsPerStudent должно быть между 1 и " + (S - 1));
        }

        submissionDAO.deletePendingReviews(assignmentId);

        Map<UUID, Integer> doneByReviewer = submissionDAO
                .countCompletedByReviewer(assignmentId)
                .stream().collect(Collectors.toMap(ReviewCount::getId, ReviewCount::getTotal));

        Map<UUID, Integer> doneBySubmission = submissionDAO
                .countCompletedBySubmission(assignmentId)
                .stream().collect(Collectors.toMap(ReviewCount::getId, ReviewCount::getTotal));

        PriorityQueue<UUID> reviewersPQ = new PriorityQueue<>(Comparator.comparing(
                id -> doneByReviewer.getOrDefault(id, 0)
        ));
        subs.forEach(s -> {
            UUID sid = s.getSubmissionStudentId();
            if (doneByReviewer.getOrDefault(sid, 0) < k) {
                reviewersPQ.add(sid);
            }
        });

        List<SubmissionWithReviewsResponse> toFill = subs.stream()
                .filter(s -> doneBySubmission.getOrDefault(s.getSubmissionStudentId(), 0) < k)
                .toList();

        LocalDateTime now = LocalDateTime.now();

        for (SubmissionWithReviewsResponse s : toFill) {
            UUID subId = s.getSubmissionStudentId();
            int already = doneBySubmission.getOrDefault(subId, 0);
            int need = k - already;

            for (int i = 0; i < need; i++) {
                if (reviewersPQ.isEmpty()) {
                    throw new BusinessException(ErrorCode.INVALID_REQUEST,
                            "Нет свободных рецензентов для submission " + subId);
                }
                UUID reviewerId = reviewersPQ.poll();

                if (reviewerId.equals(subId)) {
                    if (reviewersPQ.isEmpty()) {
                        throw new BusinessException(ErrorCode.INVALID_REQUEST,
                                "Невозможно подобрать рецензента, отличный от автора " + subId);
                    }
                    UUID next = reviewersPQ.poll();
                    reviewersPQ.add(reviewerId);
                    reviewerId = next;
                }

                submissionDAO.insertReviewTask(
                        assignmentId,
                        subId,
                        reviewerId,
                        now
                );

                doneBySubmission.merge(subId, 1, Integer::sum);
                int newCount = doneByReviewer.merge(reviewerId, 1, Integer::sum);
                if (newCount < k) {
                    reviewersPQ.add(reviewerId);
                }
            }
        }

        return listSubmissionsWithReviews(courseId, assignmentId, teacherEmail);
    }

    private void checkOwnership(UUID courseId, String teacherEmail) {
        UUID teacherId = commonDAO.findUserIdByEmail(teacherEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        boolean owns = commonDAO.isCourseOwnedByUser(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owns) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }
    }
}