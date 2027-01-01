
package com.stash.Stash_Backend.snippet.controller;

import com.stash.Stash_Backend.snippet.dto.CreateSnippetRequest;
import com.stash.Stash_Backend.snippet.dto.SnippetResponse;
import com.stash.Stash_Backend.snippet.dto.UpdateSnippetRequest;
import com.stash.Stash_Backend.snippet.service.SnippetService;
import com.stash.Stash_Backend.snippet.dto.UpdateSnippetTagsRequest;
import com.stash.Stash_Backend.tag.dto.TagResponse;
import com.stash.Stash_Backend.snippet.entity.SnippetVisibility;
import org.springframework.data.domain.Page;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/v1/snippets")
public class SnippetController {

    private final SnippetService snippetService;

    public SnippetController(SnippetService snippetService) {
        this.snippetService = snippetService;
    }

    // Create a new snippet
    @PostMapping
    public ResponseEntity<SnippetResponse> createSnippet(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody CreateSnippetRequest request
    ) {

        SnippetResponse response =
                snippetService.createSnippet(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @GetMapping
    public ResponseEntity<List<SnippetResponse>> getMySnippets(
            @AuthenticationPrincipal UUID userId
    ) {

        List<SnippetResponse> snippets =
                snippetService.getMySnippets(userId);

        return ResponseEntity.ok(snippets);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SnippetResponse> getSnippetById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId
    ) {
        SnippetResponse response =
                snippetService.getSnippetById(id, userId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SnippetResponse> updateSnippet(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody UpdateSnippetRequest request
    ) {
        SnippetResponse response =
                snippetService.updateSnippet(id, userId, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSnippet(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId
    ) {
        snippetService.deleteSnippet(id, userId);

        return ResponseEntity.noContent().build();
    }


    @PutMapping("/{id}/tags")
    public ResponseEntity<SnippetResponse> updateSnippetTags(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody UpdateSnippetTagsRequest request
    ) {

        return ResponseEntity.ok(
                snippetService.updateSnippetTags(id, userId, request)
        );
    }

    @GetMapping("/{id}/tags")
    public ResponseEntity<List<TagResponse>> getSnippetTags(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId
    ) {

        return ResponseEntity.ok(
                snippetService.getSnippetTags(id, userId)
        );
    }


    @GetMapping("/search")
    public ResponseEntity<Page<SnippetResponse>> searchSnippets(

            @AuthenticationPrincipal UUID userId,

            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            String language,

            @RequestParam(required = false)
            UUID categoryId,

            @RequestParam(required = false)
            UUID tagId,

            @RequestParam(required = false)
            SnippetVisibility visibility,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String direction

    ) {

        Page<SnippetResponse> response =
                snippetService.searchSnippets(
                        userId,
                        keyword,
                        language,
                        categoryId,
                        tagId,
                        visibility,
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(response);
    }

}
