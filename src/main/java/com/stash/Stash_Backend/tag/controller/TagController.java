
package com.stash.Stash_Backend.tag.controller;

import com.stash.Stash_Backend.tag.dto.CreateTagRequest;
import com.stash.Stash_Backend.tag.dto.UpdateTagRequest;
import com.stash.Stash_Backend.tag.dto.TagResponse;
import com.stash.Stash_Backend.tag.service.TagService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @PostMapping
    public ResponseEntity<TagResponse> createTag(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody CreateTagRequest request
    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tagService.createTag(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<TagResponse>> getMyTags(
            @AuthenticationPrincipal UUID userId
    ) {

        return ResponseEntity.ok(tagService.getMyTags(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TagResponse> getTagById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId
    ) {

        return ResponseEntity.ok(
                tagService.getTagById(id, userId)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<TagResponse> updateTag(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody UpdateTagRequest request
    ) {

        return ResponseEntity.ok(
                tagService.updateTag(id, userId, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId
    ) {

        tagService.deleteTag(id, userId);

        return ResponseEntity.noContent().build();
    }
}
