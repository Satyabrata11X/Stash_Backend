
package com.stash.Stash_Backend.snippet.repository;

import com.stash.Stash_Backend.snippet.entity.Snippet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SnippetRepository
        extends JpaRepository<Snippet, UUID>,
        JpaSpecificationExecutor<Snippet> {

    List<Snippet> findAllByUserId(UUID userId);

    Optional<Snippet> findByIdAndUserId(
            UUID id,
            UUID userId
    );

    boolean existsByIdAndUserId(
            UUID id,
            UUID userId
    );

    long countByUserId(UUID userId);
}
