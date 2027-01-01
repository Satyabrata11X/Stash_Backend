
package com.stash.Stash_Backend.tag.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTagRequest(

        @NotBlank(message = "Tag name is required")
        @Size(max = 100, message = "Tag name cannot exceed 100 characters")
        String name,

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description

) {}
