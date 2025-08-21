package com.studpeerbackend.common;

import com.studpeerbackend.common.data.UserIdAndEmail;
import com.studpeerbackend.common.data.UserProfile;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindList;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;
import java.util.Optional;
import java.util.Set;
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
    boolean isStudentEnrolledInCourse(@Bind("courseId") UUID courseId,
                                      @Bind("userId") UUID userId);

    @SqlQuery("""
            SELECT u.email AS email,
                   (u.first_name || ' ' || u.last_name) AS full_name
              FROM users u
             WHERE u.email IN (<emails>)
            """)
    @RegisterBeanMapper(UserProfile.class)
    List<UserProfile> findFullNamesByEmails(@BindList("emails") Set<String> emails);

    @SqlQuery("SELECT email, id FROM users WHERE email IN (<emails>)")
    @RegisterBeanMapper(UserIdAndEmail.class)
    List<UserIdAndEmail> findUserIdsByEmails(@BindList("emails") Set<String> emails);
}
