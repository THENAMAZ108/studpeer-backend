package com.studpeerbackend.feature.student.course;

import com.studpeerbackend.feature.student.course.retrieval.StudentCourseRetrievalService;
import com.studpeerbackend.feature.student.course.retrieval.data.StudentCourseRetrievalResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentCourseController {

    private final StudentCourseRetrievalService service;

    @GetMapping("/course")
    public ResponseEntity<List<StudentCourseRetrievalResponse>> listCourses(Authentication authentication) {
        String email = authentication.getName();
        var dtoList = service.getStudentCourses(email);
        return ResponseEntity.ok(dtoList);
    }
}
