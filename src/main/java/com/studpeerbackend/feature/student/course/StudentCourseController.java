package com.studpeerbackend.feature.student.course;

import com.studpeerbackend.feature.student.course.retrieval.StudentCourseRetrievalService;
import com.studpeerbackend.feature.student.course.retrieval.data.StudentCourseRetrievalResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentCourseController {

    private final StudentCourseRetrievalService service;

    @GetMapping("/course/{courseId}")
    public ResponseEntity<StudentCourseRetrievalResponse> get(@PathVariable UUID courseId,
                                                              Authentication authentication) {
        var email = authentication.getName();

        var result = service.getById(courseId, email);
        return ResponseEntity.ok().body(result);
    }

    @GetMapping("/course")
    public ResponseEntity<List<StudentCourseRetrievalResponse>> listCourses(Authentication authentication) {
        String email = authentication.getName();
        var dtoList = service.getAll(email);
        return ResponseEntity.ok(dtoList);
    }
}
