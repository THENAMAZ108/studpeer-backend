package com.studpeerbackend.feature.teacher.review;

import com.studpeerbackend.feature.teacher.review.data.ReviewCount;
import com.studpeerbackend.feature.teacher.review.data.ReviewForSubmissionResponse;
import com.studpeerbackend.feature.teacher.review.data.SubmissionWithReviewsResponse;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@JdbiRepository
public interface SubmissionReviewDAO {

    @SqlQuery("""
            SELECT
              s.student_id                       AS submissionStudentId,
              u.first_name || ' ' || u.last_name AS studentFullName,
              s.submitted_at                     AS submittedAt,
              s.link                             AS link,
              s.file_name                        AS fileName,
              s.content_type                     AS contentType
            FROM assignment_submission s
              JOIN users u ON u.id = s.student_id
            WHERE s.assignment_id = :assignmentId
            """)
    @RegisterBeanMapper(SubmissionWithReviewsResponse.class)
    List<SubmissionWithReviewsResponse> findAllSubmissions(
            @Bind("assignmentId") UUID assignmentId
    );

    @SqlQuery("""
            SELECT
              r.submission_id                    AS submissionStudentId,
              r.reviewer_id                      AS reviewerId,
              u.first_name || ' ' || u.last_name AS reviewerFullName,
              r.grade                            AS grade,
              r.comment                          AS comment,
              r.reviewed_at                      AS reviewedAt
            FROM submission_review r
              JOIN users u ON u.id = r.reviewer_id
            WHERE r.assignment_id = :assignmentId
            """)
    @RegisterBeanMapper(ReviewForSubmissionResponse.class)
    List<ReviewForSubmissionResponse> findAllReviews(
            @Bind("assignmentId") UUID assignmentId
    );

    @SqlUpdate("""
            DELETE FROM submission_review
             WHERE assignment_id = :assignmentId
               AND status = 'PENDING'
            """)
    void deletePendingReviews(@Bind("assignmentId") UUID assignmentId);

    @SqlUpdate("""
            INSERT INTO submission_review(
              assignment_id,
              submission_id,
              reviewer_id,
              assigned_at,
              status
            ) VALUES (
              :assignmentId,
              :submissionId,
              :reviewerId,
              :assignedAt,
              'PENDING'
            )
            ON CONFLICT (assignment_id, submission_id, reviewer_id) DO NOTHING
            """)
    void insertReviewTask(
            @Bind("assignmentId") UUID assignmentId,
            @Bind("submissionId") UUID submissionId,
            @Bind("reviewerId") UUID reviewerId,
            @Bind("assignedAt") LocalDateTime assignedAt
    );

    @SqlQuery("""
            SELECT
              reviewer_id AS id,
              COUNT(*)     AS total
            FROM submission_review
            WHERE assignment_id = :assignmentId
              AND status = 'COMPLETED'
            GROUP BY reviewer_id
            """)
    @RegisterBeanMapper(ReviewCount.class)
    List<ReviewCount> countCompletedByReviewer(
            @Bind("assignmentId") UUID assignmentId
    );

    @SqlQuery("""
            SELECT
              submission_id AS id,
              COUNT(*)       AS total
            FROM submission_review
            WHERE assignment_id = :assignmentId
              AND status = 'COMPLETED'
            GROUP BY submission_id
            """)
    @RegisterBeanMapper(ReviewCount.class)
    List<ReviewCount> countCompletedBySubmission(
            @Bind("assignmentId") UUID assignmentId
    );
}