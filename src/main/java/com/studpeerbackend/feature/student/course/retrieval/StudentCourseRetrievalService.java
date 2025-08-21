package com.studpeerbackend.feature.student.course.retrieval;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.student.course.retrieval.data.StudentCourseRetrievalResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudentCourseRetrievalService {

    private final CommonDAO commonDAO;
    private final StudentCourseRetrievalDAO studentCourseDAO;

    public List<StudentCourseRetrievalResponse> getStudentCourses(String email) {
        UUID studentId = commonDAO.findStudentIdByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        var entities = studentCourseDAO.findCoursesByStudent(studentId);

        return StudentCourseRetrievalMapper.toResponse(entities);
    }
}
