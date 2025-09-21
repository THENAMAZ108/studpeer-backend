package com.studpeerbackend.feature.teacher.review;

import com.studpeerbackend.feature.teacher.review.data.SubmissionWithReviewsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teacher/course/{courseId}/assignment/{assignmentId}/review")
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

    @PostMapping("/allocate")
    public ResponseEntity<List<SubmissionWithReviewsResponse>> allocate(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            Authentication auth
    ) {
        var data = service.allocateReviews(courseId, assignmentId, auth.getName());
        return ResponseEntity.ok(data);
    }
}