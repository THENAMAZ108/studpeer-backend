package com.studpeerbackend.feature.student.assignment.retrieval;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.assignment.retrieval.AssignmentRetrievalDAO;
import com.studpeerbackend.feature.teacher.assignment.retrieval.AssignmentRetrievalMapper;
import com.studpeerbackend.feature.teacher.assignment.retrieval.data.AssignmentRetrievalResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentAssignmentRetrievalService {

    private final CommonDAO commonDAO;
    private final AssignmentRetrievalDAO retrievalDAO;

    public List<AssignmentRetrievalResponse> getAllByCourse(UUID courseId, String studentEmail) {
        UUID studentId = commonDAO.findUserIdByEmail(studentEmail)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", studentEmail);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
        ensureStudentEnrolledInCourse(courseId, studentId);

        var entities = retrievalDAO.findAllByCourse(courseId);
        return AssignmentRetrievalMapper.toResponseList(entities);
    }

    public AssignmentRetrievalResponse getById(UUID courseId, UUID assignmentId, String studentEmail) {
        UUID studentId = commonDAO.findUserIdByEmail(studentEmail)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", studentEmail);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
        ensureStudentEnrolledInCourse(courseId, studentId);

        var opt = retrievalDAO.getByCourseAndAssignment(courseId, assignmentId);
        var entity = opt.orElseThrow(() -> {
            log.warn("Assignment not found for student view: courseId={}, assignmentId={}", courseId, assignmentId);
            return new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND);
        });

        return AssignmentRetrievalMapper.toResponse(entity);
    }

    private void ensureStudentEnrolledInCourse(UUID courseId, UUID studentId) {
        boolean enrolled = commonDAO.isStudentEnrolledInCourse(courseId, studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!enrolled) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }
    }
}
