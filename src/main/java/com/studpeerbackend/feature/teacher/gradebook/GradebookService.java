package com.studpeerbackend.feature.teacher.gradebook;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.assignment.retrieval.AssignmentRetrievalDAO;
import com.studpeerbackend.feature.teacher.course.retrieval.CourseRetrievalDAO;
import com.studpeerbackend.feature.teacher.gradebook.data.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GradebookService {

    private final CommonDAO commonDAO;
    private final CourseRetrievalDAO courseDAO;
    private final AssignmentRetrievalDAO assignmentDAO;
    private final GradebookDAO gradebookDAO;

    @Transactional(readOnly = true)
    public GradebookResponse generateCourseGradebook(UUID courseId, String requesterEmail) {
        UUID teacherId = commonDAO.findTeacherIdByEmail(requesterEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.TEACHER_PROFILE_MISSING));
        boolean owned = commonDAO.isCourseOwnedByUser(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!Boolean.TRUE.equals(owned)) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }

        List<AssignmentBrief> assignments = gradebookDAO.findCompletedAssignments(courseId);
        List<UUID> assignmentIds = assignments.stream().map(AssignmentBrief::getAssignmentId).collect(Collectors.toList());

        List<CourseParticipant> participants = gradebookDAO.findCourseParticipants(courseId);

        Map<UUID, Map<UUID, SubmissionAggregate>> submissionMap = Collections.emptyMap();
        if (!assignmentIds.isEmpty()) {
            List<SubmissionAggregate> subs = gradebookDAO.findSubmissionAggregates(assignmentIds);
            submissionMap = subs.stream().collect(Collectors.groupingBy(SubmissionAggregate::getStudentId,
                    Collectors.toMap(SubmissionAggregate::getAssignmentId, s -> s)));
        }

        Map<UUID, Double> assignmentAverages = Collections.emptyMap();
        if (!assignmentIds.isEmpty()) {
            List<AssignmentAverage> avgRows = gradebookDAO.findAssignmentAverages(assignmentIds);
            Map<UUID, Double> temp = new HashMap<>();
            for (AssignmentAverage r : avgRows) {
                BigDecimal v = r.getAssignmentAvg();
                temp.put(r.getAssignmentId(), v == null ? null : v.setScale(2, RoundingMode.HALF_UP).doubleValue());
            }
            assignmentAverages = temp;
        }

        List<GradebookRowDto> rows = new ArrayList<>();
        int submittedCount = 0;
        for (var p : participants) {
            UUID studentId = p.getStudentId();
            Map<UUID, AssignmentScoreDto> scores = new LinkedHashMap<>();
            int completed = 0;
            for (UUID aid : assignmentIds) {
                SubmissionAggregate sub = Optional.ofNullable(submissionMap.get(studentId))
                        .map(m -> m.get(aid)).orElse(null);
                if (sub == null) {
                    scores.put(aid, new AssignmentScoreDto(null, 0, null));
                } else {
                    Double score = sub.getAvgScore() == null ? null : sub.getAvgScore().setScale(2, RoundingMode.HALF_UP).doubleValue();
                    if (sub.getSubmittedAt() != null) completed++;
                    scores.put(aid, new AssignmentScoreDto(score, sub.getReviewsCount(), sub.getSubmittedAt()));
                }
            }
            if (completed > 0) submittedCount++;
            int total = assignmentIds.size();
            int missing = total - completed;
            Double finalRaw = computeFinalRaw(scores);
            rows.add(new GradebookRowDto(studentId, p.getFullName(), p.getEmail(), p.getGroupName(),
                    p.getEducationalProgram(), p.getCourse(), completed, missing, finalRaw, scores));
        }

        Double overallAverage = computeOverallAverage(rows);

        var course = courseDAO.getByTeacherAndCourseId(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));

        MetaDto meta = new MetaDto(courseId, course.getTitle(), LocalDateTime.now(), "course-gradebook", assignmentIds);

        List<ColumnDto> columns = buildColumns(assignments);

        AggregatesDto aggregates = new AggregatesDto(assignmentAverages, overallAverage, participants.size(), submittedCount);

        return new GradebookResponse(meta, columns, rows, aggregates);
    }

    private Double computeFinalRaw(Map<UUID, AssignmentScoreDto> scores) {
        List<Double> vals = scores.values().stream().map(AssignmentScoreDto::getScore).filter(Objects::nonNull).toList();
        if (vals.isEmpty()) return null;
        BigDecimal sum = vals.stream().map(BigDecimal::valueOf).reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(vals.size()), 2, RoundingMode.HALF_UP).doubleValue();
    }

    private Double computeOverallAverage(List<GradebookRowDto> rows) {
        List<Double> finals = rows.stream().map(GradebookRowDto::getFinalScoreRaw).filter(Objects::nonNull).toList();
        if (finals.isEmpty()) return null;
        BigDecimal sum = finals.stream().map(BigDecimal::valueOf).reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(finals.size()), 2, RoundingMode.HALF_UP).doubleValue();
    }

    private List<ColumnDto> buildColumns(List<AssignmentBrief> assignments) {
        List<ColumnDto> base = List.of(
                new ColumnDto("studentId", "studentId", "string"),
                new ColumnDto("fullName", "fullName", "string"),
                new ColumnDto("email", "email", "string"),
                new ColumnDto("group", "group", "string"),
                new ColumnDto("educationalProgram", "educationalProgram", "string"),
                new ColumnDto("course", "course", "number"),
                new ColumnDto("completedAssignmentsCount", "completedAssignmentsCount", "number"),
                new ColumnDto("missingAssignmentsCount", "missingAssignmentsCount", "number"),
                new ColumnDto("finalScoreRaw", "finalScoreRaw", "number")
        );
        List<ColumnDto> assignmentCols = assignments.stream()
                .map(a -> new ColumnDto("assignment_" + a.getAssignmentId(), a.getTitle(), "number"))
                .toList();
        List<ColumnDto> all = new ArrayList<>(base);
        all.addAll(assignmentCols);
        return all;
    }
}