
package com.stash.Stash_Backend.sharing.controller;

import com.stash.Stash_Backend.sharing.dto.*;
import com.stash.Stash_Backend.sharing.service.SharingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shares")
public class SharingController {

    private final SharingService sharingService;

    public SharingController(SharingService sharingService) {
        this.sharingService = sharingService;
    }

    // Share a snippet with another registered user.
    @PostMapping("/snippets/{snippetId}")
    public ResponseEntity<ShareResponse> shareSnippet(
            @PathVariable UUID snippetId,
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody CreateShareRequest request
    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sharingService.shareSnippet(
                        userId, snippetId, request
                ));
    }

    // Get snippets shared by the authenticated user.
    @GetMapping("/sent")
    public ResponseEntity<List<ShareResponse>> getSentShares(
            @AuthenticationPrincipal UUID userId
    ) {

        return ResponseEntity.ok(
                sharingService.getSentShares(userId)
        );
    }

    // Get snippets shared with the authenticated user.
    @GetMapping("/received")
    public ResponseEntity<List<SharedSnippetResponse>> getReceivedShares(
            @AuthenticationPrincipal UUID userId
    ) {

        return ResponseEntity.ok(
                sharingService.getReceivedShares(userId)
        );
    }

    // Update recipient permission.
    @PutMapping("/{shareId}/permission")
    public ResponseEntity<ShareResponse> updateSharePermission(
            @PathVariable UUID shareId,
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody UpdateSharePermissionRequest request
    ) {

        return ResponseEntity.ok(
                sharingService.updateSharePermission(
                        shareId, userId, request
                )
        );
    }

    // Revoke a share.
    @DeleteMapping("/{shareId}")
    public ResponseEntity<Void> revokeShare(
            @PathVariable UUID shareId,
            @AuthenticationPrincipal UUID userId
    ) {

        sharingService.revokeShare(shareId, userId);

        return ResponseEntity.noContent().build();
    }

    // Open a snippet shared with the authenticated recipient.
    @GetMapping("/snippets/{snippetId}")
    public ResponseEntity<SharedSnippetResponse> getSharedSnippet(
            @PathVariable UUID snippetId,
            @AuthenticationPrincipal UUID userId
    ) {

        return ResponseEntity.ok(
                sharingService.getSharedSnippet(snippetId, userId)
        );
    }
}
