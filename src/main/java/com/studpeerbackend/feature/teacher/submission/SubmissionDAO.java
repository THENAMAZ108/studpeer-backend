package com.studpeerbackend.feature.teacher.submission;

import com.studpeerbackend.feature.teacher.submission.data.SubmissionFileResponse;
import com.studpeerbackend.feature.teacher.submission.data.SubmissionOverviewResponse;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface SubmissionDAO {

    @SqlQuery("""
            SELECT
              s.student_id              AS studentId,
              u.first_name || ' ' || u.last_name
                                        AS studentFullName,
              s.submitted_at            AS submittedAt,
              s.link                    AS link,
              s.file_name               AS fileName,
              s.content_type            AS contentType
            FROM assignment_submission s
              JOIN users u ON u.id = s.student_id
            WHERE s.assignment_id = :assignmentId
            ORDER BY s.submitted_at DESC
            """)
    @RegisterBeanMapper(SubmissionOverviewResponse.class)
    List<SubmissionOverviewResponse> findAllByAssignment(@Bind("assignmentId") UUID assignmentId);

    @SqlQuery("""
            SELECT
              file_name    AS fileName,
              content_type AS contentType,
              file_data    AS data
            FROM assignment_submission
            WHERE assignment_id = :assignmentId
              AND student_id    = :studentId
            """)
    @RegisterBeanMapper(SubmissionFileResponse.class)
    Optional<SubmissionFileResponse> findFileByAssignmentAndStudent(
            @Bind("assignmentId") UUID assignmentId,
            @Bind("studentId") UUID studentId
    );
}
