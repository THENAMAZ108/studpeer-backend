package com.studpeerbackend.feature.teacher.assignment.retrieval;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.assignment.retrieval.data.AssignmentRetrievalResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssignmentRetrievalService {

    private final CommonDAO commonDAO;
    private final AssignmentRetrievalDAO retrievalDAO;

    public List<AssignmentRetrievalResponse> getAllByCourse(UUID courseId, String teacherEmail) {
        UUID teacherId = commonDAO.findUserIdByEmail(teacherEmail)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", teacherEmail);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
        ensureCourseOwnedByUser(courseId, teacherId);

        var entities = retrievalDAO.findAllByCourse(courseId);
        return AssignmentRetrievalMapper.toResponseList(entities);
    }

    public AssignmentRetrievalResponse getById(UUID courseId, UUID assignmentId, String teacherEmail) {
        UUID teacherId = commonDAO.findUserIdByEmail(teacherEmail)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", teacherEmail);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
        ensureCourseOwnedByUser(courseId, teacherId);

        var opt = retrievalDAO.getByCourseAndAssignment(courseId, assignmentId);
        var entity = opt.orElseThrow(() -> {
            log.warn("Assignment not found: courseId={}, assignmentId={}", courseId, assignmentId);
            return new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND);
        });

        return AssignmentRetrievalMapper.toResponse(entity);
    }

    private void ensureCourseOwnedByUser(UUID courseId, UUID teacherId) {
        boolean owned = commonDAO.isCourseOwnedByUser(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owned) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }
    }
}
