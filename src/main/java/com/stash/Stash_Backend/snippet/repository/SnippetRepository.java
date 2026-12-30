
package com.stash.Stash_Backend.snippet.repository;

import com.stash.Stash_Backend.snippet.entity.Snippet;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SnippetRepository
        extends JpaRepository<Snippet, UUID> {

    // Get all snippets belonging to a specific user
    List<Snippet> findAllByUserId(UUID userId);

    // Get one snippet only if it belongs to the authenticated user
    Optional<Snippet> findByIdAndUserId(UUID id, UUID userId);

    // Check whether a snippet belongs to a specific user
    boolean existsByIdAndUserId(UUID id, UUID userId);

    // Count snippets belonging to a specific user
    long countByUserId(UUID userId);
}
