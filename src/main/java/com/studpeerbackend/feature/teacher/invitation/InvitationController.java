package com.studpeerbackend.feature.teacher.invitation;

import com.studpeerbackend.feature.teacher.invitation.data.InvitationCreationRequest;
import com.studpeerbackend.feature.teacher.invitation.data.InvitationCreationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class InvitationController {

    private final InvitationService invitationService;

    @PostMapping("/invitation")
    public ResponseEntity<InvitationCreationResponse> create(@RequestBody @Valid InvitationCreationRequest request,
                                                             Authentication authentication) {

        var result = invitationService.createInvitation(request, authentication);
        return ResponseEntity.ok().body(result);
    }

//    @PutMapping("/invitation/{invitationId}/reinvite")
//    public ResponseEntity<ReinviteResponse> accept(@PathVariable UUID invitationId,
//                                                         @RequestBody @Valid ReinviteRequest request,
//                                                         Authentication authentication) {
//
//    }
}
