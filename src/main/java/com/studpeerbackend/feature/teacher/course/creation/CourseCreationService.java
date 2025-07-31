package com.studpeerbackend.feature.teacher.course.creation;

import com.studpeerbackend.db.entity.course.CourseEntity;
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

    private final CourseCreationDAO courseCreationDAO;

    @Transactional
    public CourseCreationResultDTO createCourse(CourseCreationRequest request) {
        validateUser(request.getCreatedBy());
        validateTeacherRole(request.getCreatedBy());
        validateTitleUniqueForTeacher(request.getTitle(), request.getCreatedBy());

        CourseEntity course = courseCreationDAO.insertCourse(request);

        if (!courseCreationDAO.isParticipant(course.getId(), request.getCreatedBy())) {
            courseCreationDAO.insertParticipant(course.getId(), request.getCreatedBy());
        }

        return toResultDTO(course);
    }

    private void validateUser(UUID userId) {
        if (!courseCreationDAO.userExists(userId)) {
            log.warn("User {} not found", userId);
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
    }

    private void validateTeacherRole(UUID userId) {
        if (!courseCreationDAO.isTeacher(userId)) {
            log.warn("User {} is not a teacher", userId);
            throw new BusinessException(ErrorCode.USER_NOT_TEACHER);
        }
    }

    private void validateTitleUniqueForTeacher(String title, UUID teacherId) {
        if (Boolean.TRUE.equals(courseCreationDAO.titleExistsForTeacher(title, teacherId))) {
            log.warn("Teacher {} already has a course titled '{}'", teacherId, title);
            throw new BusinessException(ErrorCode.COURSE_ALREADY_EXISTS);
        }
    }

    private CourseCreationResultDTO toResultDTO(CourseEntity entity) {
        return CourseCreationResultDTO.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .isActive(entity.getIsActive())
                .build();
    }
}
