package com.studpeerbackend.feature.teacher.course.participant;

import com.studpeerbackend.common.data.UserIdAndEmail;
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
                u.id    AS id,
                u.email AS email
            FROM course_participant cp
            JOIN users u ON cp.user_id = u.id
            WHERE cp.course_id = :courseId
            """)
    @RegisterBeanMapper(UserIdAndEmail.class)
    List<UserIdAndEmail> findStudentsByCourse(@Bind("courseId") UUID courseId);
}
