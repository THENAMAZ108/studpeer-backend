package com.studpeerbackend.feature.teacher.course;

import com.studpeerbackend.feature.teacher.course.creation.CourseCreationService;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationRequest;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationResultDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class CourseController {

    private final CourseCreationService courseService;
//    private final CourseEditService courseEditService;
//    private final CourseRetrievalService courseRetrievalService;
//    private final CourseDeletionService courseDeletionService;

    @PostMapping("/course")
    public ResponseEntity<CourseCreationResultDTO> create(@RequestBody @Valid CourseCreationRequest request,
                                                          Authentication authentication) {
        String email = authentication.getName();

        CourseCreationResultDTO result = courseService.createCourse(request, email);

        var location = ServletUriComponentsBuilder
                .fromCurrentRequest()                // /api/teacher/course
                .replacePath("/api/teacher/course/{id}")
                .buildAndExpand(result.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(result);
    }

//    @PutMapping("/course")
//    public ResponseEntity<CourseEditResultDTO> edit(@RequestBody @Valid CourseEditRequest request) {
//        return null;
//    }
//
//    @GetMapping("/course/{id}")
//    public ResponseEntity<CourseDTO> get(@PathVariable UUID id) {
//        return null;
//    }
//
//    @GetMapping("/course")
//    public ResponseEntity<List<CourseDTO>> getAll() {
//        return null;
//    }
//
//    @DeleteMapping("/course/{id}")
//    public ResponseEntity<Void> delete(@PathVariable Long id) {
//        return null;
//    }
}
