
package com.stash.Stash_Backend.snippet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateSnippetRequest(

        @NotBlank(message = "Snippet title is required")
        @Size(max = 150, message = "Title cannot exceed 150 characters")
        String title,

        String description,

        @NotBlank(message = "Programming language is required")
        @Size(max = 50, message = "Language cannot exceed 50 characters")
        String language,

        @NotBlank(message = "Code content is required")
        String codeContent,

        String notes,

        UUID categoryId

) {}
