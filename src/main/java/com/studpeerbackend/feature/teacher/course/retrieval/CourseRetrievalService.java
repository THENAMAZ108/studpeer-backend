package com.studpeerbackend.feature.teacher.course.retrieval;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.course.retrieval.data.CourseRetrievalResultDTO;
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

    public List<CourseRetrievalResultDTO> getAll(String email) {
        var teacherId = getTeacherId(email);

        var courseEntityList = courseRetrievalDAO.listCoursesByTeacher(teacherId);
        return CourseRetrievalMapper.toResultDTOList(courseEntityList);
    }

    public CourseRetrievalResultDTO getById(UUID courseId, String email) {
        var teacherId = getTeacherId(email);

        var courseEntity = courseRetrievalDAO.getCourseById(courseId, teacherId)
                .orElseThrow(() -> {
                    log.warn("Course with id={} and owner={} not found", courseId, email);
                    return new BusinessException(ErrorCode.COURSE_NOT_FOUND);
                });

        return CourseRetrievalMapper.toResultDTO(courseEntity);
    }

    private UUID getTeacherId(String email) {
        return commonDAO.findUserIdByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", email);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
    }
}
