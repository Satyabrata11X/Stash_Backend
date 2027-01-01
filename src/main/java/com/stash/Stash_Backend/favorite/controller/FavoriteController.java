
package com.stash.Stash_Backend.favorite.controller;

import com.stash.Stash_Backend.favorite.dto.FavoriteStatusResponse;
import com.stash.Stash_Backend.favorite.service.FavoriteService;

import com.stash.Stash_Backend.snippet.dto.SnippetResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // Add favorite.
    @PostMapping("/{snippetId}")
    public ResponseEntity<FavoriteStatusResponse> addFavorite(
            @PathVariable UUID snippetId,
            @AuthenticationPrincipal UUID userId
    ) {

        FavoriteStatusResponse response =
                favoriteService.addFavorite(userId, snippetId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Remove favorite.
    @DeleteMapping("/{snippetId}")
    public ResponseEntity<Void> removeFavorite(
            @PathVariable UUID snippetId,
            @AuthenticationPrincipal UUID userId
    ) {

        favoriteService.removeFavorite(userId, snippetId);

        return ResponseEntity.noContent().build();
    }

    // Get all favorites.
    @GetMapping
    public ResponseEntity<List<SnippetResponse>> getMyFavorites(
            @AuthenticationPrincipal UUID userId
    ) {

        return ResponseEntity.ok(
                favoriteService.getMyFavorites(userId)
        );
    }

    // Check favorite status.
    @GetMapping("/{snippetId}/status")
    public ResponseEntity<FavoriteStatusResponse> getFavoriteStatus(
            @PathVariable UUID snippetId,
            @AuthenticationPrincipal UUID userId
    ) {

        return ResponseEntity.ok(
                favoriteService.getFavoriteStatus(userId, snippetId)
        );
    }
}
