package com.studpeerbackend.feature.auth;

import com.studpeerbackend.db.entity.user.UserEntity;
import com.studpeerbackend.feature.auth.data.StudentCreationDTO;
import com.studpeerbackend.feature.auth.data.TeacherCreationDTO;
import com.studpeerbackend.feature.auth.data.UserCreationDTO;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.UUID;

@JdbiRepository
public interface RegistrationDAO {

    @SqlQuery("""
            SELECT COUNT(*) > 0 FROM users WHERE email = :email
            """)
    Boolean emailExists(@Bind("email") String email);

    @SqlUpdate("""
              INSERT INTO users (
                email,
                password_hash,
                first_name,
                last_name,
                created_at,
                updated_at
              ) VALUES (
                :email,
                :passwordHash,
                :firstName,
                :lastName,
                :createdAt,
                :updatedAt
              )
                RETURNING *
            """)
    @GetGeneratedKeys
    @RegisterBeanMapper(UserEntity.class)
    UserEntity insertUser(@BindBean UserCreationDTO user);

    /**
     * Вставляем связь user–role и возвращаем название роли.
     */
    @SqlQuery("""
                WITH inserted AS (
                  INSERT INTO user_role (user_id, role_id)
                  SELECT :userId, id
                    FROM role
                   WHERE name = :roleName
                  RETURNING role_id
                )
                SELECT name
                  FROM role
                 WHERE id IN (SELECT role_id FROM inserted)
            """)
    String insertUserRole(
            @Bind("userId") UUID userId,
            @Bind("roleName") String roleName
    );

    @SqlUpdate("""
              INSERT INTO student_profile (
                user_id,
                university,
                faculty,
                course,
                stream,
                group_name
              ) VALUES (
                :userId,
                :university,
                :faculty,
                :course,
                :stream,
                :groupName
              )
            """)
    void insertStudentProfile(@BindBean StudentCreationDTO dto);

    @SqlUpdate("""
              INSERT INTO teacher_profile (
                user_id,
                position,
                organization,
                department
              ) VALUES (
                :userId,
                :position,
                :organization,
                :department
              )
            """)
    void insertTeacherProfile(@BindBean TeacherCreationDTO dto);
}
