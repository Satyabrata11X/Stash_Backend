
package com.stash.Stash_Backend.sharing.dto;

import com.stash.Stash_Backend.sharing.entity.SharePermission;

import jakarta.validation.constraints.NotNull;

public record UpdateSharePermissionRequest(

        @NotNull(message = "Share permission is required")
        SharePermission permission

) {}
