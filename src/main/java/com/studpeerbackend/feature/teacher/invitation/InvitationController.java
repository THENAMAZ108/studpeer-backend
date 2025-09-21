package com.studpeerbackend.feature.teacher.invitation;

import com.studpeerbackend.feature.teacher.invitation.data.BulkInvitationResponse;
import com.studpeerbackend.feature.teacher.invitation.data.InvitationCreationRequest;
import com.studpeerbackend.feature.teacher.invitation.data.InvitationCreationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/teacher/invitation")
@RequiredArgsConstructor
public class InvitationController {

    private final InvitationService invitationService;
    private final BulkInvitationService bulkService;

    @PostMapping(value = "/bulk", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BulkInvitationResponse> bulkInvite(
            @RequestParam UUID courseId,
            @RequestPart("file") MultipartFile file,
            Authentication auth
    ) {
        var resp = bulkService.bulkInvite(courseId, file, auth.getName());
        return ResponseEntity.ok(resp);
    }

    @PostMapping
    public ResponseEntity<InvitationCreationResponse> create(@RequestBody @Valid InvitationCreationRequest request,
                                                             Authentication authentication) {

        var result = invitationService.createInvitation(request, authentication);
        return ResponseEntity.ok().body(result);
    }
}
