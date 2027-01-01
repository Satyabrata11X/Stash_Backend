
package com.stash.Stash_Backend.snippet.service;

import com.stash.Stash_Backend.snippet.entity.Snippet;
import com.stash.Stash_Backend.snippet.entity.SnippetVisibility;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class SnippetSpecification {

    private SnippetSpecification() {
    }

    public static Specification<Snippet> search(
            UUID userId,
            String keyword,
            String language,
            UUID categoryId,
            UUID tagId,
            SnippetVisibility visibility
    ) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Always restrict results to the authenticated user.
            predicates.add(
                    criteriaBuilder.equal(
                            root.get("user").get("id"),
                            userId
                    )
            );

            // Search title, description, notes and code.
            if (keyword != null && !keyword.isBlank()) {

                String searchValue =
                        "%" + keyword.trim().toLowerCase() + "%";

                Predicate title = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")),
                        searchValue
                );

                Predicate description = criteriaBuilder.like(
                        criteriaBuilder.lower(
                                criteriaBuilder.coalesce(
                                        root.get("description"), ""
                                )
                        ),
                        searchValue
                );

                Predicate notes = criteriaBuilder.like(
                        criteriaBuilder.lower(
                                criteriaBuilder.coalesce(
                                        root.get("notes"), ""
                                )
                        ),
                        searchValue
                );

                Predicate code = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("codeContent")),
                        searchValue
                );

                predicates.add(
                        criteriaBuilder.or(
                                title, description, notes, code
                        )
                );
            }

            // Filter by programming language.
            if (language != null && !language.isBlank()) {

                predicates.add(
                        criteriaBuilder.equal(
                                criteriaBuilder.lower(
                                        root.get("language")
                                ),
                                language.trim().toLowerCase()
                        )
                );
            }

            // Filter by category.
            if (categoryId != null) {

                predicates.add(
                        criteriaBuilder.equal(
                                root.get("category").get("id"),
                                categoryId
                        )
                );
            }

            // Filter by tag.
            if (tagId != null) {

                var tagJoin = root.join("tags", JoinType.INNER);

                predicates.add(
                        criteriaBuilder.equal(
                                tagJoin.get("id"),
                                tagId
                        )
                );

                query.distinct(true);
            }

            // Filter by visibility.
            if (visibility != null) {

                predicates.add(
                        criteriaBuilder.equal(
                                root.get("visibility"),
                                visibility
                        )
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}
