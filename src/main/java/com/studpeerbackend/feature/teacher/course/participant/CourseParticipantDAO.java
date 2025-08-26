package com.studpeerbackend.feature.teacher.course.participant;

import com.studpeerbackend.common.data.UserIdAndEmail;
import com.studpeerbackend.feature.teacher.course.participant.data.StudentInfoDTO;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;
import java.util.UUID;

@JdbiRepository
public interface CourseParticipantDAO {

    @SqlQuery("""
                SELECT
                  u.email                     AS email,
                  cp.full_name                AS fullName,
                  cp.educational_program      AS educationalProgram,
                  cp.course                   AS course,
                  cp.group_name               AS groupName
                FROM course_participant cp
                  JOIN users u ON cp.user_id = u.id
                WHERE cp.course_id = :courseId
            """)
    @RegisterBeanMapper(StudentInfoDTO.class)
    List<StudentInfoDTO> findEnrolledDetails(@Bind("courseId") UUID courseId);

    @SqlQuery("""
                SELECT
                  email,
                  full_name           AS fullName,
                  educational_program AS educationalProgram,
                  course,
                  group_name          AS groupName,
                  status              AS status
                FROM invitation
                WHERE course_id = :courseId
                  AND status <> 'ACCEPTED'
            """)
    @RegisterBeanMapper(StudentInfoDTO.class)
    List<StudentInfoDTO> findInvitedDetails(@Bind("courseId") UUID courseId);

    @SqlQuery("""
            SELECT
                u.id    AS id,
                u.email AS email
            FROM course_participant cp
            JOIN users u ON cp.user_id = u.id
            WHERE cp.course_id = :courseId
            """)
    @RegisterBeanMapper(UserIdAndEmail.class)
    List<UserIdAndEmail> findStudentsByCourse(@Bind("courseId") UUID courseId);
}
