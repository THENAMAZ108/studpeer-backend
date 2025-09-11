package com.studpeerbackend.feature.teacher.review;

import com.studpeerbackend.feature.teacher.review.data.SubmissionWithReviewsResponse;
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
@RequestMapping("/api/teacher/course/{courseId}/assignment/{assignmentId}/submission/review")
@RequiredArgsConstructor
public class SubmissionReviewController {

    private final SubmissionReviewService service;

    @GetMapping
    public ResponseEntity<List<SubmissionWithReviewsResponse>> getSubmissionsWithReviews(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            Authentication auth
    ) {
        var data = service.listSubmissionsWithReviews(courseId, assignmentId, auth.getName());
        return ResponseEntity.ok(data);
    }
}