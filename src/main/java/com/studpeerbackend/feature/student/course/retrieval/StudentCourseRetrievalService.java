package com.studpeerbackend.feature.student.course.retrieval;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.student.course.retrieval.data.StudentCourseRetrievalResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentCourseRetrievalService {

    private final CommonDAO commonDAO;
    private final StudentCourseRetrievalDAO studentCourseDAO;

    public List<StudentCourseRetrievalResponse> getAll(String email) {
        var studentId = getStudentId(email);

        var entities = studentCourseDAO.findAllByStudentId(studentId);

        return StudentCourseRetrievalMapper.toResponse(entities);
    }

    public StudentCourseRetrievalResponse getById(UUID courseId, String email) {
        var studentId = getStudentId(email);

        var entity = studentCourseDAO.findCourseByStudentAndCourseId(studentId, courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));

        return StudentCourseRetrievalMapper.toResponse(entity);
    }

    private UUID getStudentId(String email) {
        return commonDAO.findUserIdByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", email);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
    }
}
