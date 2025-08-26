package com.studpeerbackend.feature.student.invitation;

import com.studpeerbackend.db.entity.InvitationEntity;
import com.studpeerbackend.feature.student.invitation.data.ParticipantCreationDTO;
import com.studpeerbackend.feature.student.invitation.data.StudentInvitationResponse;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface StudentInvitationDAO {

    @SqlQuery("""
            SELECT
              inv.id                              AS id,
              c.title                             AS courseTitle,
              c.description                       AS courseDescription,
              (u.first_name || ' ' || u.last_name) AS teacherFullName
            FROM invitation inv
            JOIN course    c ON inv.course_id  = c.id
            JOIN users     u ON c.created_by   = u.id
            WHERE inv.email  = :studentEmail
              AND inv.status = 'PENDING'
              AND (inv.expires_at IS NULL OR inv.expires_at > now())
            ORDER BY inv.created_at DESC
            """)
    @RegisterBeanMapper(StudentInvitationResponse.class)
    List<StudentInvitationResponse> findPendingInvitations(@Bind("studentEmail") String studentEmail);

    @SqlUpdate("""
            UPDATE invitation
               SET status = :newStatus,
                   updated_at = now()
             WHERE id = :invitationId
            """)
    void updateStatus(
            @Bind("invitationId") UUID invitationId,
            @Bind("newStatus") String newStatus
    );

    @SqlQuery("""
            SELECT
              id,
              course_id      AS courseId,
              email,
              full_name      AS fullName,
              educational_program AS educationalProgram,
              course,
              group_name     AS groupName
            FROM invitation
            WHERE id = :invitationId
              AND email = :email
              AND status = 'PENDING'
              AND (expires_at IS NULL OR expires_at > now())
            """)
    @RegisterBeanMapper(InvitationEntity.class)
    Optional<InvitationEntity> findPendingByIdAndEmail(
            @Bind("invitationId") UUID invitationId,
            @Bind("email") String studentEmail
    );

    @SqlUpdate("""
            INSERT INTO course_participant (
              course_id,
              user_id,
              joined_at,
              full_name,
              educational_program,
              course,
              group_name
            ) VALUES (
              :courseId,
              :userId,
              now(),
              :fullName,
              :educationalProgram,
              :course,
              :groupName
            )
            """)
    void insertParticipant(@BindBean ParticipantCreationDTO bean);
}
