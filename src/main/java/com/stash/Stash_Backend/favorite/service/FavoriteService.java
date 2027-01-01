
package com.stash.Stash_Backend.favorite.service;

import com.stash.Stash_Backend.common.exception.FavoriteAlreadyExistsException;
import com.stash.Stash_Backend.common.exception.FavoriteNotFoundException;
import com.stash.Stash_Backend.common.exception.SnippetNotFoundException;
import com.stash.Stash_Backend.common.exception.UserNotFoundException;

import com.stash.Stash_Backend.favorite.dto.FavoriteStatusResponse;
import com.stash.Stash_Backend.favorite.entity.Favorite;
import com.stash.Stash_Backend.favorite.repository.FavoriteRepository;

import com.stash.Stash_Backend.snippet.dto.SnippetResponse;
import com.stash.Stash_Backend.snippet.entity.Snippet;
import com.stash.Stash_Backend.snippet.repository.SnippetRepository;

import com.stash.Stash_Backend.user.entity.User;
import com.stash.Stash_Backend.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final SnippetRepository snippetRepository;
    private final UserRepository userRepository;

    public FavoriteService(
            FavoriteRepository favoriteRepository,
            SnippetRepository snippetRepository,
            UserRepository userRepository
    ) {
        this.favoriteRepository = favoriteRepository;
        this.snippetRepository = snippetRepository;
        this.userRepository = userRepository;
    }

    // Add a snippet to favorites.
    @Transactional
    public FavoriteStatusResponse addFavorite(
            UUID userId,
            UUID snippetId
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        Snippet snippet = snippetRepository
                .findByIdAndUserId(snippetId, userId)
                .orElseThrow(() ->
                        new SnippetNotFoundException("Snippet not found")
                );

        if (favoriteRepository.existsByUserIdAndSnippetId(
                userId, snippetId
        )) {
            throw new FavoriteAlreadyExistsException(
                    "Snippet is already in favorites"
            );
        }

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setSnippet(snippet);

        favoriteRepository.save(favorite);

        return new FavoriteStatusResponse(snippetId, true);
    }

    // Remove a snippet from favorites.
    @Transactional
    public void removeFavorite(
            UUID userId,
            UUID snippetId
    ) {

        Favorite favorite = favoriteRepository
                .findByUserIdAndSnippetId(userId, snippetId)
                .orElseThrow(() ->
                        new FavoriteNotFoundException(
                                "Favorite not found"
                        )
                );

        favoriteRepository.delete(favorite);
    }

    // Get all favorite snippets.
    @Transactional(readOnly = true)
    public List<SnippetResponse> getMyFavorites(UUID userId) {

        return favoriteRepository
                .findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(favorite ->
                        SnippetResponse.from(favorite.getSnippet())
                )
                .toList();
    }

    // Check favorite status.
    @Transactional(readOnly = true)
    public FavoriteStatusResponse getFavoriteStatus(
            UUID userId,
            UUID snippetId
    ) {

        snippetRepository
                .findByIdAndUserId(snippetId, userId)
                .orElseThrow(() ->
                        new SnippetNotFoundException("Snippet not found")
                );

        boolean favorited =
                favoriteRepository.existsByUserIdAndSnippetId(
                        userId, snippetId
                );

        return new FavoriteStatusResponse(snippetId, favorited);
    }
}
