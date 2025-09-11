package com.studpeerbackend.feature.teacher.review;

import com.studpeerbackend.feature.teacher.review.data.ReviewForSubmissionResponse;
import com.studpeerbackend.feature.teacher.review.data.SubmissionWithReviewsResponse;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;
import java.util.UUID;

@JdbiRepository
public interface SubmissionReviewDAO {

    @SqlQuery("""
            SELECT
              s.student_id               AS submissionStudentId,
              u.first_name || ' ' || u.last_name AS studentFullName,
              s.submitted_at             AS submittedAt,
              s.link                     AS link,
              s.file_name                AS fileName,
              s.content_type             AS contentType
            FROM assignment_submission s
              JOIN users u ON u.id = s.student_id
            WHERE s.assignment_id = :assignmentId
            """)
    @RegisterBeanMapper(SubmissionWithReviewsResponse.class)
    List<SubmissionWithReviewsResponse> findAllSubmissions(@Bind("assignmentId") UUID assignmentId);

    @SqlQuery("""
            SELECT
              r.submission_id               AS submissionStudentId,
              r.reviewer_id                 AS reviewerId,
              u.first_name || ' ' || u.last_name AS reviewerFullName,
              r.grade                       AS grade,
              r.comment                     AS comment,
              r.reviewed_at                 AS reviewedAt
            FROM submission_review r
              JOIN users u ON u.id = r.reviewer_id
            WHERE r.assignment_id = :assignmentId
            """)
    @RegisterBeanMapper(ReviewForSubmissionResponse.class)
    List<ReviewForSubmissionResponse> findAllReviews(@Bind("assignmentId") UUID assignmentId);
}