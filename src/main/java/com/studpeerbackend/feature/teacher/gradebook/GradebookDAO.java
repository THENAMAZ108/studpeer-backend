package com.studpeerbackend.feature.teacher.gradebook;

import com.studpeerbackend.feature.teacher.gradebook.data.AssignmentAverage;
import com.studpeerbackend.feature.teacher.gradebook.data.AssignmentBrief;
import com.studpeerbackend.feature.teacher.gradebook.data.CourseParticipant;
import com.studpeerbackend.feature.teacher.gradebook.data.SubmissionAggregate;
import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.BindList;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;
import java.util.UUID;

@JdbiRepository
public interface GradebookDAO {

    @SqlQuery("""
            SELECT
              a.id AS assignmentId,
              a.title AS title
            FROM assignment a
            WHERE a.course_id = :courseId
              AND a.stage = 'RESULTS'
            ORDER BY a.created_at
            """)
    @RegisterBeanMapper(AssignmentBrief.class)
    List<AssignmentBrief> findCompletedAssignments(UUID courseId);

    @SqlQuery("""
            SELECT
              cp.user_id AS studentId,
              cp.full_name AS fullName,
              u.email AS email,
              cp.group_name AS groupName
            FROM course_participant cp
              JOIN users u ON u.id = cp.user_id
            WHERE cp.course_id = :courseId
            ORDER BY cp.full_name
            """)
    @RegisterBeanMapper(CourseParticipant.class)
    List<CourseParticipant> findCourseParticipants(UUID courseId);

    @SqlQuery("""
            SELECT
              s.assignment_id AS assignmentId,
              s.student_id AS studentId,
              s.submitted_at AS submittedAt,
              CASE WHEN s.submitted_at <= a.submission_deadline THEN 'SUBMITTED' ELSE 'LATE' END AS submissionStatus,
              avg_sr.avg_score AS avgScore,
              COALESCE(avg_sr.reviews_count, 0) AS reviewsCount
            FROM assignment_submission s
              JOIN assignment a ON a.id = s.assignment_id
              LEFT JOIN (
                  SELECT
                    sr.assignment_id,
                    sr.submission_id,
                    AVG(sr.grade)::numeric(10,2) AS avg_score,
                    COUNT(sr.reviewer_id) AS reviews_count
                  FROM submission_review sr
                  WHERE sr.assignment_id IN (<assignmentIds>)
                  GROUP BY sr.assignment_id, sr.submission_id
              ) avg_sr ON avg_sr.assignment_id = s.assignment_id AND avg_sr.submission_id = s.student_id
            WHERE s.assignment_id IN (<assignmentIds>)
            """)
    @RegisterBeanMapper(SubmissionAggregate.class)
    List<SubmissionAggregate> findSubmissionAggregates(@BindList("assignmentIds") List<UUID> assignmentIds);

    @SqlQuery("""
            SELECT
              sr.assignment_id AS assignmentId,
              AVG(sr.grade)::numeric(10,2) AS assignmentAvg
            FROM submission_review sr
            WHERE sr.assignment_id IN (<assignmentIds>)
            GROUP BY sr.assignment_id
            """)
    @RegisterBeanMapper(AssignmentAverage.class)
    List<AssignmentAverage> findAssignmentAverages(@BindList("assignmentIds") List<UUID> assignmentIds);
}