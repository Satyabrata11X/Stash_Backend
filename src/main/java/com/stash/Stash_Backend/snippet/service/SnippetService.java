
package com.stash.Stash_Backend.snippet.service;

import com.stash.Stash_Backend.category.entity.Category;
import com.stash.Stash_Backend.category.repository.CategoryRepository;
import com.stash.Stash_Backend.common.exception.CategoryNotFoundException;
import com.stash.Stash_Backend.common.exception.InvalidShareException;
import com.stash.Stash_Backend.common.exception.InvalidTagAssignmentException;
import com.stash.Stash_Backend.common.exception.SnippetNotFoundException;
import com.stash.Stash_Backend.common.exception.UserNotFoundException;

import com.stash.Stash_Backend.sharing.entity.SharePermission;
import com.stash.Stash_Backend.sharing.repository.SnippetShareRepository;

import com.stash.Stash_Backend.snippet.dto.CreateSnippetRequest;
import com.stash.Stash_Backend.snippet.dto.SnippetResponse;
import com.stash.Stash_Backend.snippet.dto.UpdateSnippetRequest;
import com.stash.Stash_Backend.snippet.dto.UpdateSnippetTagsRequest;

import com.stash.Stash_Backend.snippet.entity.Snippet;
import com.stash.Stash_Backend.snippet.entity.SnippetVisibility;
import com.stash.Stash_Backend.snippet.repository.SnippetRepository;

import com.stash.Stash_Backend.tag.entity.Tag;
import com.stash.Stash_Backend.tag.repository.TagRepository;

import com.stash.Stash_Backend.user.entity.User;
import com.stash.Stash_Backend.user.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class SnippetService {

    private final SnippetRepository snippetRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final SnippetShareRepository shareRepository;

    public SnippetService(
            SnippetRepository snippetRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            TagRepository tagRepository,
            SnippetShareRepository shareRepository
    ) {
        this.snippetRepository = snippetRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.shareRepository = shareRepository;
    }

    // Create a new snippet.
    @Transactional
    public SnippetResponse createSnippet(
            UUID userId,
            CreateSnippetRequest request
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        Snippet snippet = new Snippet();

        snippet.setUser(user);
        snippet.setTitle(request.title().trim());
        snippet.setDescription(request.description());
        snippet.setLanguage(request.language().trim());
        snippet.setCodeContent(request.codeContent());
        snippet.setNotes(request.notes());

        snippet.setCategory(
                getCategoryForUser(request.categoryId(), userId));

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
                        new SnippetNotFoundException("Snippet not found"));

        return SnippetResponse.from(snippet);
    }

    // Update snippet: owner or recipient with EDIT permission.
    @Transactional
    public SnippetResponse updateSnippet(
            UUID snippetId,
            UUID userId,
            UpdateSnippetRequest request
    ) {
        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() ->
                        new SnippetNotFoundException("Snippet not found"));

        boolean isOwner = snippet.getUser().getId().equals(userId);

        if (!isOwner) {
            var share = shareRepository
                    .findBySnippetIdAndRecipientId(snippetId, userId)
                    .orElseThrow(() ->
                            new SnippetNotFoundException("Snippet not found"));

            if (share.getPermission() != SharePermission.EDIT) {
                throw new InvalidShareException(
                        "You do not have permission to edit this snippet");
            }
        }

        snippet.setTitle(request.title().trim());
        snippet.setDescription(request.description());
        snippet.setLanguage(request.language().trim());
        snippet.setCodeContent(request.codeContent());
        snippet.setNotes(request.notes());

        // Only the owner can change the category.
        if (isOwner) {
            snippet.setCategory(
                    getCategoryForUser(request.categoryId(), userId));
        }

        return SnippetResponse.from(
                snippetRepository.save(snippet));
    }

    // Delete an existing snippet. Only its owner can delete it.
    @Transactional
    public void deleteSnippet(
            UUID snippetId,
            UUID userId
    ) {
        Snippet snippet = snippetRepository
                .findByIdAndUserId(snippetId, userId)
                .orElseThrow(() ->
                        new SnippetNotFoundException("Snippet not found"));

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
                        new CategoryNotFoundException("Category not found"));
    }

    // Update snippet tags. Only the owner can manage tags.
    @Transactional
    public SnippetResponse updateSnippetTags(
            UUID snippetId,
            UUID userId,
            UpdateSnippetTagsRequest request
    ) {
        Snippet snippet = snippetRepository
                .findByIdAndUserId(snippetId, userId)
                .orElseThrow(() ->
                        new SnippetNotFoundException("Snippet not found"));

        Set<UUID> requestedIds = request.tagIds();

        if (requestedIds.size() > 100) {
            throw new InvalidTagAssignmentException(
                    "A snippet cannot have more than 100 tags");
        }

        List<Tag> tags = tagRepository.findAllByIdInAndUserId(
                List.copyOf(requestedIds),
                userId);

        if (tags.size() != requestedIds.size()) {
            throw new InvalidTagAssignmentException(
                    "One or more tags do not exist or do not belong to you");
        }

        snippet.setTags(new HashSet<>(tags));

        return SnippetResponse.from(
                snippetRepository.save(snippet));
    }

    // Get tags assigned to an owned snippet.
    @Transactional(readOnly = true)
    public List<com.stash.Stash_Backend.tag.dto.TagResponse>
    getSnippetTags(UUID snippetId, UUID userId) {

        Snippet snippet = snippetRepository
                .findByIdAndUserId(snippetId, userId)
                .orElseThrow(() ->
                        new SnippetNotFoundException("Snippet not found"));

        return snippet.getTags()
                .stream()
                .map(com.stash.Stash_Backend.tag.dto.TagResponse::from)
                .toList();
    }

    // Search and filter the authenticated user's snippets.
    @Transactional(readOnly = true)
    public Page<SnippetResponse> searchSnippets(
            UUID userId,
            String keyword,
            String language,
            UUID categoryId,
            UUID tagId,
            SnippetVisibility visibility,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100");
        }

        List<String> allowedSortFields = List.of(
                "createdAt",
                "updatedAt",
                "title");

        if (!allowedSortFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field");
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort direction must be asc or desc");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy));

        var specification = SnippetSpecification.search(
                userId,
                keyword,
                language,
                categoryId,
                tagId,
                visibility);

        return snippetRepository
                .findAll(specification, pageable)
                .map(SnippetResponse::from);
    }
}
