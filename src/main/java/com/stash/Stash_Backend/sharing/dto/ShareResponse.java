
package com.stash.Stash_Backend.sharing.dto;

import com.stash.Stash_Backend.sharing.entity.SnippetShare;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ShareResponse(

        UUID id,
        UUID snippetId,
        String snippetTitle,
        UUID ownerId,
        UUID recipientId,
        String recipientEmail,
        String permission,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {

    public static ShareResponse from(SnippetShare share) {

        return new ShareResponse(
                share.getId(),
                share.getSnippet().getId(),
                share.getSnippet().getTitle(),
                share.getOwner().getId(),
                share.getRecipient().getId(),
                share.getRecipient().getEmail(),
                share.getPermission().name(),
                share.getCreatedAt(),
                share.getUpdatedAt()
        );
    }
}
