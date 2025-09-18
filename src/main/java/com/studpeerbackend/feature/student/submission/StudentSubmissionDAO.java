package com.studpeerbackend.feature.student.submission;

import com.studpeerbackend.db.entity.AssignmentEntity;
import com.studpeerbackend.feature.student.submission.data.AssignmentSubmissionDTO;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface StudentSubmissionDAO {

    @SqlQuery("""
            SELECT
              link,
              file_name,
              content_type,
              file_data
            FROM assignment_submission
            WHERE assignment_id = :assignmentId
              AND student_id    = :studentId
            """)
    @RegisterBeanMapper(AssignmentSubmissionDTO.class)
    Optional<AssignmentSubmissionDTO> findByAssignmentAndStudent(
            @Bind("assignmentId") UUID assignmentId,
            @Bind("studentId") UUID studentId
    );

    @SqlUpdate("""
            INSERT INTO assignment_submission (
              assignment_id,
              student_id,
              submitted_at,
              link,
              file_name,
              content_type,
              file_data
            ) VALUES (
              :assignmentId,
              :studentId,
              now(),
              :link,
              :fileName,
              :contentType,
              :fileData
            )
            ON CONFLICT (assignment_id, student_id)
            DO UPDATE SET
              submitted_at = now(),
              link         = COALESCE(EXCLUDED.link, assignment_submission.link),
              file_name    = COALESCE(EXCLUDED.file_name, assignment_submission.file_name),
              content_type = COALESCE(EXCLUDED.content_type, assignment_submission.content_type),
              file_data    = COALESCE(EXCLUDED.file_data, assignment_submission.file_data)
            """)
    void upsertSubmission(@BindBean AssignmentSubmissionDTO dto);

    @SqlQuery("""
            SELECT
              id,
              course_id,
              title,
              description,
              evaluation_criteria,
              created_by,
              created_at,
              updated_at,
              submission_deadline,
              review_deadline,
              stage,
              reviews_per_student,
              score_min,
              score_max
            FROM assignment
            WHERE course_id = :courseId
              AND id        = :assignmentId
            """)
    @RegisterBeanMapper(AssignmentEntity.class)
    Optional<AssignmentEntity> getAssignmentByCourseAndAssignment(
            @Bind("courseId") UUID courseId,
            @Bind("assignmentId") UUID assignmentId
    );
}
