package com.studpeerbackend.common;

import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface CommonDAO {

    @SqlQuery("SELECT id FROM users WHERE email = :email")
    Optional<UUID> findUserIdByEmail(@Bind("email") String email);

    @SqlQuery("""
              SELECT r.name
                FROM role r
                JOIN user_role ur ON r.id = ur.role_id
                JOIN users u ON u.id = ur.user_id
               WHERE u.email = :email
            """)
    List<String> findRoles(@Bind("email") String email);

    @SqlQuery("""
             SELECT u.id
               FROM users u
               JOIN user_role ur ON u.id = ur.user_id
               JOIN role r ON ur.role_id = r.id
              WHERE r.name = 'TEACHER'
                AND u.email = :email
            """)
    Optional<UUID> findTeacherIdByEmail(@Bind("email") String email);

    @SqlQuery("""
             SELECT u.id
               FROM users u
               JOIN user_role ur ON u.id = ur.user_id
               JOIN role r ON ur.role_id = r.id
              WHERE r.name = 'STUDENT'
                AND u.email = :email
            """)
    Optional<UUID> findStudentIdByEmail(@Bind("email") String email);


    @SqlQuery("""
            SELECT (created_by = :teacherId)
              FROM course
             WHERE id = :courseId
            """)
    Optional<Boolean> isCourseOwnedByUser(@Bind("courseId") UUID courseId,
                                          @Bind("teacherId") UUID teacherId);

    @SqlQuery("""
            SELECT EXISTS (
              SELECT 1
                FROM course_participant
               WHERE course_id = :courseId
                 AND user_id = :userId
            )
            """)
    Optional<Boolean> isStudentEnrolledInCourse(@Bind("courseId") UUID courseId,
                                      @Bind("userId") UUID userId);

}
