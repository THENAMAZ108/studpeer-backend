package com.studpeerbackend.feature.teacher.course.creation;

import com.studpeerbackend.db.entity.course.CourseEntity;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationDTO;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.UUID;

@JdbiRepository
public interface CourseCreationDAO {

    @SqlUpdate("""
            INSERT INTO course (
              title,
              description,
              created_by,
              created_at,
              updated_at,
              is_active
            ) VALUES (
              :title,
              :description,
              :createdBy,
              now(),
              now(),
              true
            )
            RETURNING *
            """)
    @GetGeneratedKeys
    @RegisterBeanMapper(CourseEntity.class)
    CourseEntity insertCourse(@BindBean CourseCreationDTO dto);

    @SqlQuery("""
            SELECT COUNT(*) > 0
              FROM course
             WHERE title      = :title
               AND created_by = :teacherId
            """)
    Boolean titleExistsForTeacher(
            @Bind("title") String title,
            @Bind("teacherId") UUID teacherId
    );

    @SqlQuery("""
            SELECT COUNT(*) > 0
              FROM course_participant
             WHERE course_id = :courseId
               AND user_id   = :userId
            """)
    Boolean isParticipant(
            @Bind("courseId") UUID courseId,
            @Bind("userId") UUID userId
    );

    @SqlUpdate("""
            INSERT INTO course_participant (
              course_id,
              user_id,
              joined_at
            ) VALUES (
              :courseId,
              :userId,
              now()
            )
            """)
    void insertParticipant(
            @Bind("courseId") UUID courseId,
            @Bind("userId") UUID userId
    );
}
