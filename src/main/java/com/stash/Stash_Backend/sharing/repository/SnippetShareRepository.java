
package com.stash.Stash_Backend.sharing.repository;

import com.stash.Stash_Backend.sharing.entity.SnippetShare;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SnippetShareRepository
        extends JpaRepository<SnippetShare, UUID> {

    Optional<SnippetShare> findBySnippetIdAndOwnerIdAndRecipientId(
            UUID snippetId,
            UUID ownerId,
            UUID recipientId
    );

    boolean existsBySnippetIdAndOwnerIdAndRecipientId(
            UUID snippetId,
            UUID ownerId,
            UUID recipientId
    );

    List<SnippetShare> findAllByOwnerIdOrderByCreatedAtDesc(
            UUID ownerId
    );

    List<SnippetShare> findAllByRecipientIdOrderByCreatedAtDesc(
            UUID recipientId
    );

    Optional<SnippetShare> findBySnippetIdAndRecipientId(
            UUID snippetId,
            UUID recipientId
    );

    Optional<SnippetShare> findByIdAndOwnerId(
            UUID id,
            UUID ownerId
    );

    void deleteBySnippetIdAndOwnerIdAndRecipientId(
            UUID snippetId,
            UUID ownerId,
            UUID recipientId
    );
}
