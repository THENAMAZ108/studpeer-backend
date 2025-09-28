package com.studpeerbackend.feature.teacher.gradebook;

import com.studpeerbackend.feature.teacher.gradebook.data.GradebookResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/teacher/course/{courseId}/gradebook")
@RequiredArgsConstructor
public class GradebookController {

    private final GradebookService gradebookService;

    @GetMapping
    public ResponseEntity<GradebookResponse> getCourseGradebook(
            @PathVariable UUID courseId,
            Authentication auth
    ) {
        var response = gradebookService.generateCourseGradebook(courseId, auth.getName());
        return ResponseEntity.ok(response);
    }
}
