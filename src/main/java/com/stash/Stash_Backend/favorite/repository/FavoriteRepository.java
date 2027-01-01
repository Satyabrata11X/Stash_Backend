
package com.stash.Stash_Backend.favorite.repository;

import com.stash.Stash_Backend.favorite.entity.Favorite;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FavoriteRepository
        extends JpaRepository<Favorite, UUID> {

    boolean existsByUserIdAndSnippetId(
            UUID userId,
            UUID snippetId
    );

    Optional<Favorite> findByUserIdAndSnippetId(
            UUID userId,
            UUID snippetId
    );

    @EntityGraph(attributePaths = {"snippet"})
    List<Favorite> findAllByUserIdOrderByCreatedAtDesc(
            UUID userId
    );

    long countByUserId(UUID userId);
}
