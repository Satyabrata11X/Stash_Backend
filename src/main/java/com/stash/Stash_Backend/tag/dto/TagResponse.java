
package com.stash.Stash_Backend.tag.dto;

import com.stash.Stash_Backend.tag.entity.Tag;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TagResponse(

        UUID id,
        String name,
        String description,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {

    public static TagResponse from(Tag tag) {

        return new TagResponse(
                tag.getId(),
                tag.getName(),
                tag.getDescription(),
                tag.getCreatedAt(),
                tag.getUpdatedAt()
        );
    }
}
