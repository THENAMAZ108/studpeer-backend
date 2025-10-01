package com.studpeerbackend.feature.teacher.assignment;

import com.studpeerbackend.feature.teacher.assignment.creation.AssignmentCreationService;
import com.studpeerbackend.feature.teacher.assignment.creation.data.AssignmentCreationRequest;
import com.studpeerbackend.feature.teacher.assignment.creation.data.AssignmentCreationResponse;
import com.studpeerbackend.feature.teacher.assignment.retrieval.AssignmentRetrievalService;
import com.studpeerbackend.feature.teacher.assignment.retrieval.data.AssignmentRetrievalResponse;
import com.studpeerbackend.feature.teacher.assignment.settings.AssignmentSettingsService;
import com.studpeerbackend.feature.teacher.assignment.settings.data.AssignmentSettingsRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teacher/course/{courseId}/assignment")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentCreationService service;
    private final AssignmentSettingsService settingsService;
    private final AssignmentRetrievalService retrievalService;

    @PostMapping
    public ResponseEntity<AssignmentCreationResponse> create(
            @PathVariable UUID courseId,
            @RequestBody @Valid AssignmentCreationRequest request,
            Authentication auth
    ) {
        var email = auth.getName();
        var response = service.createAssignment(courseId, request, email);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{assignmentId}")
    public ResponseEntity<AssignmentRetrievalResponse> update(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            @RequestBody @Valid AssignmentSettingsRequest request,
            Authentication auth
    ) {
        String email = auth.getName();
        var res = settingsService.updateAssignmentSettings(courseId, assignmentId, request, email);
        return ResponseEntity.ok(res);
    }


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
