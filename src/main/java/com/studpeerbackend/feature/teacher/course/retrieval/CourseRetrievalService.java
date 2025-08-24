package com.studpeerbackend.feature.teacher.course.retrieval;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.course.retrieval.data.CourseRetrievalResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseRetrievalService {

    private final CourseRetrievalDAO courseRetrievalDAO;
    private final CommonDAO commonDAO;

    public List<CourseRetrievalResponse> getAll(String email) {
        var teacherId = getTeacherId(email);

        var courseEntityList = courseRetrievalDAO.findAllByTeacherId(teacherId);
        return CourseRetrievalMapper.toResponse(courseEntityList);
    }

    public CourseRetrievalResponse getById(UUID courseId, String email) {
        var teacherId = getTeacherId(email);

        var courseEntity = courseRetrievalDAO.getByTeacherAndCourseId(courseId, teacherId)
                .orElseThrow(() -> {
                    log.warn("Course with id={} and owner={} not found", courseId, email);
                    return new BusinessException(ErrorCode.COURSE_NOT_FOUND);
                });

        return CourseRetrievalMapper.toResponse(courseEntity);
    }

    private UUID getTeacherId(String email) {
        return commonDAO.findUserIdByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", email);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
    }
}
