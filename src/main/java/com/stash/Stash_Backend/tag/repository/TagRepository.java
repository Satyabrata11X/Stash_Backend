
package com.stash.Stash_Backend.tag.repository;

import com.stash.Stash_Backend.tag.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TagRepository extends JpaRepository<Tag, UUID> {

    List<Tag> findAllByUserId(UUID userId);

    Optional<Tag> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByUserIdAndNameIgnoreCase(
            UUID userId,
            String name
    );

    boolean existsByUserIdAndNameIgnoreCaseAndIdNot(
            UUID userId,
            String name,
            UUID id
    );

    List<Tag> findAllByIdInAndUserId(
            List<UUID> ids,
            UUID userId
    );
}
