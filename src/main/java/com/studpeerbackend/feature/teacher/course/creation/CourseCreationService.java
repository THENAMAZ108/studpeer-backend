package com.studpeerbackend.feature.teacher.course.creation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CourseCreationService {

    private final CourseCreationDAO courseCreationDAO;
    private final CourseCreationMapper courseCreationMapper;
}
