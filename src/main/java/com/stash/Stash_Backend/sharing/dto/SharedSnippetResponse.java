
package com.stash.Stash_Backend.sharing.dto;

import com.stash.Stash_Backend.snippet.dto.SnippetResponse;

public record SharedSnippetResponse(
        SnippetResponse snippet,
        String permission,
        String ownerEmail
) {}
