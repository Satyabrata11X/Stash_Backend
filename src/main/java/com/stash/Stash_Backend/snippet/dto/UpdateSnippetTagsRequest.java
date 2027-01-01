
package com.stash.Stash_Backend.snippet.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.UUID;

public record UpdateSnippetTagsRequest(

        @NotNull(message = "Tag IDs are required")
        Set<UUID> tagIds

) {}
