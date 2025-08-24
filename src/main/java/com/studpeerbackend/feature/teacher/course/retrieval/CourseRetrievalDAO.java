package com.studpeerbackend.feature.teacher.course.retrieval;

import com.studpeerbackend.db.entity.CourseEntity;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface CourseRetrievalDAO {

    @SqlQuery("""
            SELECT
              id,
              title,
              description,
              created_by,
              created_at,
              updated_at,
              is_active
            FROM course
            WHERE created_by = :teacherId
            ORDER BY created_at DESC
            """)
    @RegisterBeanMapper(CourseEntity.class)
    List<CourseEntity> findAllByTeacherId(@Bind("teacherId") UUID teacherId);

    @SqlQuery("""
            SELECT
              id,
              title,
              description,
              created_by,
              created_at,
              updated_at,
              is_active
            FROM course
            WHERE id = :courseId AND created_by = :teacherId
            """)
    @RegisterBeanMapper(CourseEntity.class)
    Optional<CourseEntity> getByTeacherAndCourseId(UUID courseId, UUID teacherId);
}
