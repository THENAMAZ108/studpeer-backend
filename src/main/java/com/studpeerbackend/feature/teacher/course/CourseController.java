package com.studpeerbackend.feature.teacher.course;

import com.studpeerbackend.feature.teacher.course.creation.CourseCreationService;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationRequest;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationResultDTO;
import com.studpeerbackend.feature.teacher.course.retrieval.CourseRetrievalService;
import com.studpeerbackend.feature.teacher.course.retrieval.data.CourseRetrievalResultDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class CourseController {

    private final CourseCreationService courseService;
//    private final CourseEditService courseEditService;
private final CourseRetrievalService courseRetrievalService;
//    private final CourseDeletionService courseDeletionService;

    @PostMapping("/course")
    public ResponseEntity<CourseCreationResultDTO> create(@RequestBody @Valid CourseCreationRequest request,
                                                          Authentication authentication) {
        var email = authentication.getName();

        var result = courseService.createCourse(request, email);
        return ResponseEntity.ok().body(result);
    }

//    @PutMapping("/course")
//    public ResponseEntity<CourseEditResultDTO> edit(@RequestBody @Valid CourseEditRequest request) {
//        return null;
//    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<CourseRetrievalResultDTO> get(@PathVariable UUID courseId, Authentication authentication) {
        var email = authentication.getName();

        var result = courseRetrievalService.getById(courseId, email);
        return ResponseEntity.ok().body(result);
    }

    @GetMapping("/course")
    public ResponseEntity<List<CourseRetrievalResultDTO>> getAll(Authentication authentication) {
        var email = authentication.getName();

        var result = courseRetrievalService.getAll(email);
        return ResponseEntity.ok().body(result);
    }

//    @DeleteMapping("/course/{id}")
//    public ResponseEntity<Void> delete(@PathVariable Long id) {
//        return null;
//    }
}
