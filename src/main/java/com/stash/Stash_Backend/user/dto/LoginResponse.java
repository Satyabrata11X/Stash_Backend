
package com.stash.Stash_Backend.user.dto;

import java.util.UUID;

public record LoginResponse(
        String accessToken,
        String tokenType,
        UUID userId,
        String email,
        String firstName,
        String lastName,
        String role
) {
}
