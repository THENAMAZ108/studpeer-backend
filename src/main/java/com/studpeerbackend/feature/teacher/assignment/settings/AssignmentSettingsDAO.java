package com.studpeerbackend.feature.teacher.assignment.settings;

import com.studpeerbackend.db.entity.AssignmentEntity;
import com.studpeerbackend.feature.teacher.assignment.settings.data.AssignmentSettingsDTO;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface AssignmentSettingsDAO {

    @SqlQuery("""
                SELECT * FROM assignment WHERE id = :id
            """)
    @RegisterBeanMapper(AssignmentEntity.class)
    Optional<AssignmentEntity> findById(@Bind("id") UUID id);

    @SqlQuery("""
                SELECT COUNT(*) > 0
                  FROM assignment
                 WHERE course_id = :courseId
                   AND title     = :title
            """)
    Boolean titleExistsForCourse(@Bind("title") String title, @Bind("courseId") UUID courseId);

    @SqlUpdate("""
            UPDATE assignment SET
              title = :title,
              description = :description,
              evaluation_criteria = :evaluationCriteria,
              submission_deadline = :submissionDeadline,
              review_deadline = :reviewDeadline,
              reviews_per_student = :reviewsPerStudent,
              score_min = :scoreMin,
              score_max = :scoreMax,
              updated_at = now()
            WHERE id = :assignmentId
            RETURNING *
            """)
    @GetGeneratedKeys
    @RegisterBeanMapper(AssignmentEntity.class)
    AssignmentEntity updateAssignment(@BindBean AssignmentSettingsDTO dto);
}
