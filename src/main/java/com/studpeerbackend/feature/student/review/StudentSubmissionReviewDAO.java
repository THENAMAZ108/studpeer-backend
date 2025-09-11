package com.studpeerbackend.feature.student.review;

import com.studpeerbackend.feature.student.review.data.StudentReviewOverviewResponse;
import com.studpeerbackend.feature.student.review.data.StudentReviewRequest;
import com.studpeerbackend.feature.student.review.data.StudentReviewResponse;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface StudentSubmissionReviewDAO {

    @SqlQuery("""
            SELECT
              r.submission_id               AS submissionId,
              s.student_id                  AS submissionStudentId,
              u.first_name || ' ' || u.last_name AS submissionStudentFullName,
              s.submitted_at                AS submittedAt,
              s.link                        AS link,
              s.file_name                   AS fileName,
              s.content_type                AS contentType,
              r.status                      AS status,
              r.grade                       AS grade,
              r.comment                     AS comment,
              r.reviewed_at                 AS reviewedAt
            FROM submission_review r
              JOIN assignment_submission s
                ON r.assignment_id = s.assignment_id
               AND r.submission_id = s.student_id
              JOIN users u
                ON s.student_id = u.id
            WHERE r.assignment_id = :assignmentId
              AND r.reviewer_id   = :reviewerId
            ORDER BY s.submitted_at DESC
            """)
    @RegisterBeanMapper(StudentReviewOverviewResponse.class)
    List<StudentReviewOverviewResponse> findAssignedReviews(
            @Bind("assignmentId") UUID assignmentId,
            @Bind("reviewerId") UUID reviewerId
    );

    @SqlQuery("""
            SELECT
              r.status      AS status,
              r.grade       AS grade,
              r.comment     AS comment,
              r.reviewed_at AS reviewedAt
            FROM submission_review r
            WHERE r.assignment_id = :assignmentId
              AND r.submission_id = :submissionId
              AND r.reviewer_id   = :reviewerId
            """)
    @RegisterBeanMapper(StudentReviewResponse.class)
    Optional<StudentReviewResponse> findOneReview(
            @Bind("assignmentId") UUID assignmentId,
            @Bind("submissionId") UUID submissionId,
            @Bind("reviewerId") UUID reviewerId
    );

    @SqlUpdate("""
            UPDATE submission_review
               SET status      = 'REVIEWED',
                   grade       = :grade,
                   comment     = :comment,
                   reviewed_at = now()
             WHERE assignment_id = :assignmentId
               AND submission_id = :submissionId
               AND reviewer_id   = :reviewerId
            """)
    void updateReview(
            @Bind("assignmentId") UUID assignmentId,
            @Bind("submissionId") UUID submissionId,
            @Bind("reviewerId") UUID reviewerId,
            @BindBean StudentReviewRequest request
    );
}