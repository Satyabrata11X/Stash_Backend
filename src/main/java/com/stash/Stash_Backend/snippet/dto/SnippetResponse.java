
package com.stash.Stash_Backend.snippet.dto;

import com.stash.Stash_Backend.snippet.entity.Snippet;
import com.stash.Stash_Backend.tag.dto.TagResponse;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record SnippetResponse(

        UUID id,
        String title,
        String description,
        String language,
        String codeContent,
        String notes,
        String visibility,

        UUID categoryId,
        String categoryName,

        List<TagResponse> tags,

        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {

    public static SnippetResponse from(Snippet snippet) {

        return new SnippetResponse(
                snippet.getId(),
                snippet.getTitle(),
                snippet.getDescription(),
                snippet.getLanguage(),
                snippet.getCodeContent(),
                snippet.getNotes(),
                snippet.getVisibility().name(),

                snippet.getCategory() != null
                        ? snippet.getCategory().getId()
                        : null,

                snippet.getCategory() != null
                        ? snippet.getCategory().getName()
                        : null,

                snippet.getTags()
                        .stream()
                        .map(TagResponse::from)
                        .toList(),

                snippet.getCreatedAt(),
                snippet.getUpdatedAt()
        );
    }
}
