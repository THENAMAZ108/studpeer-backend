package com.studpeerbackend.feature.teacher.assignment.retrieval;

import com.studpeerbackend.db.entity.AssignmentEntity;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface AssignmentRetrievalDAO {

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
            ORDER BY created_at DESC
            """)
    @RegisterBeanMapper(AssignmentEntity.class)
    List<AssignmentEntity> findAllByCourse(@Bind("courseId") UUID courseId);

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
    Optional<AssignmentEntity> getByCourseAndAssignment(
            @Bind("courseId") UUID courseId,
            @Bind("assignmentId") UUID assignmentId
    );
}