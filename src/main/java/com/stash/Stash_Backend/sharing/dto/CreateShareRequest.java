
package com.stash.Stash_Backend.sharing.dto;

import com.stash.Stash_Backend.sharing.entity.SharePermission;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record CreateShareRequest(

        @NotNull(message = "Recipient email is required")
        @Email(message = "Enter a valid email address")
        String recipientEmail,

        @NotNull(message = "Share permission is required")
        SharePermission permission

) {}
