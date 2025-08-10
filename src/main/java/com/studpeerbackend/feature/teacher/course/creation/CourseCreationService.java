package com.studpeerbackend.feature.teacher.course.creation;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationRequest;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationResultDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseCreationService {

    private final CommonDAO commonDAO;
    private final CourseCreationDAO courseCreationDAO;

    @Transactional
    public CourseCreationResultDTO createCourse(CourseCreationRequest request, String email) {

        var teacherId = commonDAO.findUserIdByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", email);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });

        validateTitleUniqueForTeacher(request.getTitle(), teacherId);

        var courseCreationDTO = CourseCreationMapper.toCourseCreationDTO(request, teacherId);

        var course = courseCreationDAO.insertCourse(courseCreationDTO);

        if (!courseCreationDAO.isParticipant(course.getId(), teacherId)) {
            courseCreationDAO.insertParticipant(course.getId(), teacherId);
        }

        return CourseCreationMapper.toResultDTO(course);
    }

    private void validateTitleUniqueForTeacher(String title, UUID teacherId) {
        if (Boolean.TRUE.equals(courseCreationDAO.titleExistsForTeacher(title, teacherId))) {
            log.warn("Teacher {} already has a course titled '{}'", teacherId, title);
            throw new BusinessException(ErrorCode.COURSE_ALREADY_EXISTS);
        }
    }
}
