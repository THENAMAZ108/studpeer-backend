package com.studpeerbackend.feature.student.review;

import com.studpeerbackend.feature.student.review.data.StudentReviewOverviewResponse;
import com.studpeerbackend.feature.student.review.data.StudentReviewRequest;
import com.studpeerbackend.feature.student.review.data.StudentReviewResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student/course/{courseId}/assignment/{assignmentId}/review")
@RequiredArgsConstructor
public class StudentSubmissionReviewController {

    private final StudentSubmissionReviewService reviewService;

    @GetMapping
    public ResponseEntity<List<StudentReviewOverviewResponse>> listAssigned(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            Authentication auth
    ) {
        var list = reviewService.listMyReviews(
                courseId,
                assignmentId,
                auth.getName()
        );
        return ResponseEntity.ok(list);
    }

    @PostMapping("/{submissionId}")
    public ResponseEntity<StudentReviewResponse> submitReview(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            @PathVariable UUID submissionId,
            @Valid @RequestBody StudentReviewRequest request,
            Authentication auth
    ) {
        var resp = reviewService.submitReview(
                courseId,
                assignmentId,
                submissionId,
                auth.getName(),
                request
        );
        return ResponseEntity.ok(resp);
    }
}
