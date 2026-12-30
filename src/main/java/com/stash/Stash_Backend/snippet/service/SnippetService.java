
package com.stash.Stash_Backend.snippet.service;

import com.stash.Stash_Backend.category.entity.Category;
import com.stash.Stash_Backend.category.repository.CategoryRepository;

import com.stash.Stash_Backend.common.exception.CategoryNotFoundException;
import com.stash.Stash_Backend.common.exception.SnippetNotFoundException;
import com.stash.Stash_Backend.common.exception.UserNotFoundException;

import com.stash.Stash_Backend.snippet.dto.CreateSnippetRequest;
import com.stash.Stash_Backend.snippet.dto.SnippetResponse;
import com.stash.Stash_Backend.snippet.dto.UpdateSnippetRequest;

import com.stash.Stash_Backend.snippet.entity.Snippet;
import com.stash.Stash_Backend.snippet.entity.SnippetVisibility;

import com.stash.Stash_Backend.snippet.repository.SnippetRepository;

import com.stash.Stash_Backend.user.entity.User;
import com.stash.Stash_Backend.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SnippetService {

    private final SnippetRepository snippetRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public SnippetService(
            SnippetRepository snippetRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository
    ) {
        this.snippetRepository = snippetRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    // Create a new snippet
    @Transactional
    public SnippetResponse createSnippet(
            UUID userId,
            CreateSnippetRequest request
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        Snippet snippet = new Snippet();

        snippet.setUser(user);
        snippet.setTitle(request.title().trim());
        snippet.setDescription(request.description());
        snippet.setLanguage(request.language().trim());
        snippet.setCodeContent(request.codeContent());
        snippet.setNotes(request.notes());

        // Assign category only if it belongs to this user.
        snippet.setCategory(
                getCategoryForUser(request.categoryId(), userId)
        );

        // All newly created snippets are private by default.
        snippet.setVisibility(SnippetVisibility.PRIVATE);

        Snippet savedSnippet = snippetRepository.save(snippet);

        return SnippetResponse.from(savedSnippet);
    }

    // Get all snippets belonging to the authenticated user.
    @Transactional(readOnly = true)
    public List<SnippetResponse> getMySnippets(UUID userId) {

        return snippetRepository.findAllByUserId(userId)
                .stream()
                .map(SnippetResponse::from)
                .toList();
    }

    // Get one snippet belonging to the authenticated user.
    @Transactional(readOnly = true)
    public SnippetResponse getSnippetById(
            UUID snippetId,
            UUID userId
    ) {

        Snippet snippet = snippetRepository
                .findByIdAndUserId(snippetId, userId)
                .orElseThrow(() ->
                        new SnippetNotFoundException("Snippet not found")
                );

        return SnippetResponse.from(snippet);
    }

    // Update an existing snippet.
    @Transactional
    public SnippetResponse updateSnippet(
            UUID snippetId,
            UUID userId,
            UpdateSnippetRequest request
    ) {

        Snippet snippet = snippetRepository
                .findByIdAndUserId(snippetId, userId)
                .orElseThrow(() ->
                        new SnippetNotFoundException("Snippet not found")
                );

        snippet.setTitle(request.title().trim());
        snippet.setDescription(request.description());
        snippet.setLanguage(request.language().trim());
        snippet.setCodeContent(request.codeContent());
        snippet.setNotes(request.notes());

        // Update category, or remove association if categoryId is null.
        snippet.setCategory(
                getCategoryForUser(request.categoryId(), userId)
        );

        Snippet updatedSnippet = snippetRepository.save(snippet);

        return SnippetResponse.from(updatedSnippet);
    }

    // Delete an existing snippet.
    @Transactional
    public void deleteSnippet(
            UUID snippetId,
            UUID userId
    ) {

        Snippet snippet = snippetRepository
                .findByIdAndUserId(snippetId, userId)
                .orElseThrow(() ->
                        new SnippetNotFoundException("Snippet not found")
                );

        snippetRepository.delete(snippet);
    }

    // Verify that the category belongs to the authenticated user.
    private Category getCategoryForUser(
            UUID categoryId,
            UUID userId
    ) {

        if (categoryId == null) {
            return null;
        }

        return categoryRepository
                .findByIdAndUserId(categoryId, userId)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found")
                );
    }
}
