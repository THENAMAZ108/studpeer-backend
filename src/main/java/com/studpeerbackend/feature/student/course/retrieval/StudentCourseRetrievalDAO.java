package com.studpeerbackend.feature.student.course.retrieval;

import com.studpeerbackend.feature.student.course.retrieval.data.StudentCourseEntity;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface StudentCourseRetrievalDAO {

    @SqlQuery("""
            SELECT
              c.id,
              c.title,
              c.description,
              (u.first_name || ' ' || u.last_name) AS teacher_full_name
            FROM course_participant cp
            JOIN course c ON cp.course_id = c.id
            JOIN users u   ON c.created_by  = u.id
            WHERE cp.user_id = :studentId
            ORDER BY c.created_at DESC
            """)
    @RegisterBeanMapper(StudentCourseEntity.class)
    List<StudentCourseEntity> findAllByStudentId(@Bind("studentId") UUID studentId);

    @SqlQuery("""
            SELECT
              c.id,
              c.title,
              c.description,
              (u.first_name || ' ' || u.last_name) AS teacher_full_name
            FROM course_participant cp
            JOIN course c ON cp.course_id = c.id
            JOIN users u   ON c.created_by  = u.id
            WHERE cp.user_id    = :studentId
              AND cp.course_id  = :courseId
            """)
    @RegisterBeanMapper(StudentCourseEntity.class)
    Optional<StudentCourseEntity> findCourseByStudentAndCourseId(
            @Bind("studentId") UUID studentId,
            @Bind("courseId") UUID courseId
    );
}
