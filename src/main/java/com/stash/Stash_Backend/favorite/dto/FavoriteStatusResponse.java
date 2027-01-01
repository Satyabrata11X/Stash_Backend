
package com.stash.Stash_Backend.favorite.dto;

import java.util.UUID;

public record FavoriteStatusResponse(
        UUID snippetId,
        boolean favorited
) {}
