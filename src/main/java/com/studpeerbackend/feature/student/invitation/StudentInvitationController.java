package com.studpeerbackend.feature.student.invitation;

import com.studpeerbackend.feature.student.invitation.data.InvitationResponseRequest;
import com.studpeerbackend.feature.student.invitation.data.StudentInvitationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentInvitationController {

    private final StudentInvitationService service;

    @GetMapping("/invitation")
    public ResponseEntity<List<StudentInvitationResponse>> listInvitations(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(service.getPendingInvitations(email));
    }

    @PostMapping("/invitation/{invitationId}/response")
    public ResponseEntity<Void> responseInvitation(@PathVariable UUID invitationId,
                                                   @RequestBody InvitationResponseRequest request,
                                                   Authentication authentication) {
        String email = authentication.getName();
        service.responseInvitation(invitationId, email, request.getAccepted());
        return ResponseEntity.ok().build();
    }
}

