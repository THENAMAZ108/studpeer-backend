package com.studpeerbackend.feature.teacher.assignment.creation;

import com.studpeerbackend.db.entity.AssignmentEntity;
import com.studpeerbackend.feature.teacher.assignment.creation.data.AssignmentCreationDTO;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.UUID;

@JdbiRepository
public interface AssignmentCreationDAO {

    @SqlUpdate("""
            INSERT INTO assignment (
              course_id,
              title,
              description,
              evaluation_criteria,
              created_by,
              created_at,
              updated_at,
              submission_deadline,
              review_deadline,
              stage
            ) VALUES (
              :courseId,
              :title,
              :description,
              :evaluationCriteria,
              :createdBy,
              now(),
              now(),
              :submissionDeadline,
              :reviewDeadline,
              'SUBMISSION'
            )
            RETURNING *
            """)
    @GetGeneratedKeys
    @RegisterBeanMapper(AssignmentEntity.class)
    AssignmentEntity insertAssignment(@BindBean AssignmentCreationDTO dto);

    @SqlQuery("""
            SELECT COUNT(*) > 0
              FROM assignment
             WHERE course_id = :courseId
               AND title     = :title
            """)
    Boolean titleExistsForCourse(
            @Bind("title") String title,
            @Bind("courseId") UUID courseId
    );
}
