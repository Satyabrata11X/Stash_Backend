
package com.stash.Stash_Backend.category.dto;

import com.stash.Stash_Backend.category.entity.Category;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CategoryResponse(

        UUID id,
        String name,
        String description,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {

    public static CategoryResponse from(Category category) {

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
