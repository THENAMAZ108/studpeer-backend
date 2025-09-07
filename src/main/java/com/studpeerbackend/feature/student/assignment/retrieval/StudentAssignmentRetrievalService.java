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

    public List<AssignmentRetrievalResponse> getAllByCourse(UUID courseId, String teacherEmail) {
        UUID teacherId = commonDAO.findUserIdByEmail(teacherEmail)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", teacherEmail);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
        ensureStudentEnrolledInCourse(courseId, teacherId);

        var entities = retrievalDAO.findAllByCourse(courseId);
        return AssignmentRetrievalMapper.toResponseList(entities);
    }

    private void ensureStudentEnrolledInCourse(UUID courseId, UUID teacherId) {
        boolean owned = commonDAO.isStudentEnrolledInCourse(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owned) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }
    }
}
