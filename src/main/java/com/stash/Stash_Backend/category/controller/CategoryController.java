
package com.stash.Stash_Backend.category.controller;

import com.stash.Stash_Backend.category.dto.CategoryResponse;
import com.stash.Stash_Backend.category.dto.CreateCategoryRequest;
import com.stash.Stash_Backend.category.dto.UpdateCategoryRequest;
import com.stash.Stash_Backend.category.service.CategoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody CreateCategoryRequest request
    ) {

        CategoryResponse response =
                categoryService.createCategory(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getMyCategories(
            @AuthenticationPrincipal UUID userId
    ) {

        return ResponseEntity.ok(
                categoryService.getMyCategories(userId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId
    ) {

        return ResponseEntity.ok(
                categoryService.getCategoryById(id, userId)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody UpdateCategoryRequest request
    ) {

        return ResponseEntity.ok(
                categoryService.updateCategory(id, userId, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId
    ) {

        categoryService.deleteCategory(id, userId);

        return ResponseEntity.noContent().build();
    }
}
