package com.studpeerbackend.feature.student.submission;

import com.studpeerbackend.feature.student.submission.data.SubmissionLinkRetrievalResponse;
import com.studpeerbackend.feature.student.submission.data.SubmissionMetaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/student/course/{courseId}/assignment/{assignmentId}")
@RequiredArgsConstructor
public class StudentSubmissionController {

    private final StudentSubmissionService service;

    @GetMapping("/submission/link")
    public ResponseEntity<SubmissionLinkRetrievalResponse> downloadLink(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            Authentication auth
    ) {
        var response = service.downloadSubmissionLink(
                courseId, assignmentId, auth.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/submission/file")
    public ResponseEntity<org.springframework.core.io.ByteArrayResource> downloadFile(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            Authentication auth
    ) {
        var email = auth.getName();
        var fileResp = service.downloadSubmissionFile(courseId, assignmentId, email);

        var resource = new org.springframework.core.io.ByteArrayResource(fileResp.getData());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileResp.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(fileResp.getContentType()))
                .body(resource);
    }

    @GetMapping("/submission/meta")
    public ResponseEntity<SubmissionMetaResponse> submissionMeta(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            Authentication auth
    ) {
        var meta = service.getSubmissionMeta(courseId, assignmentId, auth.getName());
        return ResponseEntity.ok(meta);
    }

    @PostMapping(
            path = "/submission",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> submitWork(
            @PathVariable UUID courseId,
            @PathVariable UUID assignmentId,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestPart(value = "link", required = false) String link,
            Authentication auth
    ) {
        service.submitAssignment(
                courseId,
                assignmentId,
                auth.getName(),
                file,
                link
        );
        return ResponseEntity.ok().build();
    }
}
