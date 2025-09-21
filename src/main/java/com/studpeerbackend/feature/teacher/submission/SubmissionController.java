package com.studpeerbackend.feature.teacher.submission;

import com.studpeerbackend.feature.teacher.submission.data.SubmissionFileResponse;
import com.studpeerbackend.feature.teacher.submission.data.SubmissionOverviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teacher/course/{courseId}/assignment/{assignmentId}/submission")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService service;

    @GetMapping
    public ResponseEntity<List<SubmissionOverviewResponse>> getAll(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            Authentication auth
    ) {
        var list = service.listSubmissions(courseId, assignmentId, auth.getName());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{studentId}/file")
    public ResponseEntity<ByteArrayResource> downloadFile(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            @PathVariable UUID studentId,
            Authentication auth
    ) {
        SubmissionFileResponse resp = service.downloadStudentFile(
                courseId, assignmentId, studentId, auth.getName());

        ByteArrayResource resource = new ByteArrayResource(resp.getData());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resp.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(resp.getContentType()))
                .body(resource);
    }
}
