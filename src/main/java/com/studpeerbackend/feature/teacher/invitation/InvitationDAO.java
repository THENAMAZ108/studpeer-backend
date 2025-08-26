package com.studpeerbackend.feature.teacher.invitation;

import com.studpeerbackend.db.entity.InvitationEntity;
import com.studpeerbackend.feature.teacher.invitation.data.InvitationCreationDTO;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface InvitationDAO {

    @SqlQuery("""
            SELECT
              id,
              course_id,
              invited_by,
              email,
              status,
              full_name,
              educational_program,
              course,
              group_name,
              created_at,
              updated_at,
              expires_at
            FROM invitation
            WHERE course_id = :courseId
              AND email = :email
              AND status = 'PENDING'
              AND expires_at > now()
            """)
    @RegisterBeanMapper(InvitationEntity.class)
    Optional<InvitationEntity> findActiveInvitation(@Bind("courseId") UUID courseId,
                                                    @Bind("email") String email);

    @SqlQuery("""
            SELECT
              id,
              course_id,
              invited_by,
              email,
              status,
              full_name,
              educational_program,
              course,
              group_name,
              created_at,
              updated_at,
              expires_at
            FROM invitation
            WHERE course_id = :courseId
              AND email = :email
            """)
    @RegisterBeanMapper(InvitationEntity.class)
    Optional<InvitationEntity> findAnyInvitation(@Bind("courseId") UUID courseId,
                                                 @Bind("email") String email);

    @SqlUpdate("""
            INSERT INTO invitation (
              course_id,
              invited_by,
              email,
              status,
              full_name,
              educational_program,
              course,
              group_name,
              created_at,
              updated_at,
              expires_at
            ) VALUES (
              :courseId,
              :invitedBy,
              :email,
              'PENDING',
              :fullName,
              :educationalProgram,
              :course,
              :groupName,
              :createdAt,
              :updatedAt,
              :expiresAt
            )
            """)
    @GetGeneratedKeys("id")
    UUID insertInvitation(@BindBean InvitationCreationDTO dto);

    @SqlUpdate("""
            UPDATE invitation
               SET status     = 'PENDING',
                   updated_at = :updatedAt,
                   expires_at = :expiresAt
             WHERE id = :id
            """)
    void updateInvitation(@Bind("id") UUID id,
                          @Bind("updatedAt") LocalDateTime updatedAt,
                          @Bind("expiresAt") LocalDateTime expiresAt);

    @SqlQuery("""
            SELECT
              id,
              course_id,
              invited_by,
              email,
              status,
              full_name,
              educational_program,
              course,
              group_name,
              created_at,
              updated_at,
              expires_at
            FROM invitation
            WHERE id = :id
            """)
    @RegisterBeanMapper(InvitationEntity.class)
    Optional<InvitationEntity> findInvitationById(@Bind("id") UUID id);

    @SqlQuery("""
            SELECT
              id,
              course_id,
              invited_by,
              email,
              status,
              full_name,
              educational_program,
              course,
              group_name,
              created_at,
              updated_at,
              expires_at
            FROM invitation
            WHERE course_id = :courseId
              AND status <> 'ACCEPTED'
            """)
    @RegisterBeanMapper(InvitationEntity.class)
    List<InvitationEntity> findInvitationsNotAcceptedByCourse(@Bind("courseId") UUID courseId);
}
