package com.studpeerbackend.feature.student.assignment.retrieval;

import com.studpeerbackend.feature.teacher.assignment.retrieval.data.AssignmentRetrievalResponse;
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
@RequestMapping("/api/student/course/{courseId}/assignment")
@RequiredArgsConstructor
public class StudentAssignmentController {

    private final StudentAssignmentRetrievalService retrievalService;

    @GetMapping
    public ResponseEntity<List<AssignmentRetrievalResponse>> listAll(
            @PathVariable UUID courseId,
            Authentication auth
    ) {
        String email = auth.getName();
        var list = retrievalService.getAllByCourse(courseId, email);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{assignmentId}")
    public ResponseEntity<AssignmentRetrievalResponse> getById(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            Authentication auth
    ) {
        String email = auth.getName();
        var res = retrievalService.getById(courseId, assignmentId, email);
        return ResponseEntity.ok(res);
    }
}
