package com.duoara.invitation.controller;

import com.duoara.invitation.dto.CreateInvitationRequest;
import com.duoara.invitation.dto.InvitationCreatedResponse;
import com.duoara.invitation.dto.InvitationResponse;
import com.duoara.invitation.service.InvitationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class InvitationController {

    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @PostMapping("/spaces/{spaceId}/invitations")
    public ResponseEntity<InvitationCreatedResponse> createInvitation(
            @PathVariable UUID spaceId,
            @Valid @RequestBody CreateInvitationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(invitationService.createInvitation(spaceId, request));
    }

    @GetMapping("/invitations/{token}")
    public ResponseEntity<InvitationResponse> getInvitation(@PathVariable String token) {
        return ResponseEntity.ok(invitationService.getInvitation(token));
    }

    @PostMapping("/invitations/{token}/accept")
    public ResponseEntity<InvitationResponse> acceptInvitation(@PathVariable String token) {
        return ResponseEntity.ok(invitationService.acceptInvitation(token));
    }

    @PostMapping("/invitations/{token}/reject")
    public ResponseEntity<InvitationResponse> rejectInvitation(@PathVariable String token) {
        return ResponseEntity.ok(invitationService.rejectInvitation(token));
    }
}
