
package com.stash.Stash_Backend.sharing.service;

import com.stash.Stash_Backend.common.exception.*;

import com.stash.Stash_Backend.sharing.dto.*;
import com.stash.Stash_Backend.sharing.entity.*;
import com.stash.Stash_Backend.sharing.repository.SnippetShareRepository;

import com.stash.Stash_Backend.snippet.entity.Snippet;
import com.stash.Stash_Backend.snippet.repository.SnippetRepository;

import com.stash.Stash_Backend.user.entity.User;
import com.stash.Stash_Backend.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SharingService {

    private final SnippetShareRepository shareRepository;
    private final SnippetRepository snippetRepository;
    private final UserRepository userRepository;

    public SharingService(
            SnippetShareRepository shareRepository,
            SnippetRepository snippetRepository,
            UserRepository userRepository
    ) {
        this.shareRepository = shareRepository;
        this.snippetRepository = snippetRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ShareResponse shareSnippet(
            UUID ownerId,
            UUID snippetId,
            CreateShareRequest request
    ) {

        Snippet snippet = snippetRepository
                .findByIdAndUserId(snippetId, ownerId)
                .orElseThrow(() ->
                        new SnippetNotFoundException("Snippet not found")
                );

        String email = request.recipientEmail()
                .trim()
                .toLowerCase();

        User recipient = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("Recipient not found")
                );

        if (!Boolean.TRUE.equals(recipient.getActive())) {
            throw new InvalidShareException(
                    "Cannot share with an inactive user"
            );
        }

        if (recipient.getId().equals(ownerId)) {
            throw new InvalidShareException(
                    "You cannot share a snippet with yourself"
            );
        }

        if (shareRepository.existsBySnippetIdAndOwnerIdAndRecipientId(
                snippetId, ownerId, recipient.getId()
        )) {
            throw new SnippetAlreadySharedException(
                    "Snippet is already shared with this user"
            );
        }

        SnippetShare share = new SnippetShare();
        share.setSnippet(snippet);
        share.setOwner(snippet.getUser());
        share.setRecipient(recipient);
        share.setPermission(request.permission());

        return ShareResponse.from(shareRepository.save(share));
    }

    @Transactional(readOnly = true)
    public List<ShareResponse> getSentShares(UUID ownerId) {

        return shareRepository
                .findAllByOwnerIdOrderByCreatedAtDesc(ownerId)
                .stream()
                .map(ShareResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SharedSnippetResponse> getReceivedShares(
            UUID recipientId
    ) {

        return shareRepository
                .findAllByRecipientIdOrderByCreatedAtDesc(recipientId)
                .stream()
                .map(share -> new SharedSnippetResponse(
                        com.stash.Stash_Backend.snippet.dto.SnippetResponse
                                .from(share.getSnippet()),
                        share.getPermission().name(),
                        share.getOwner().getEmail()
                ))
                .toList();
    }

    @Transactional
    public ShareResponse updateSharePermission(
            UUID shareId,
            UUID ownerId,
            UpdateSharePermissionRequest request
    ) {

        SnippetShare share = shareRepository
                .findByIdAndOwnerId(shareId, ownerId)
                .orElseThrow(() ->
                        new SnippetShareNotFoundException("Share not found")
                );

        share.setPermission(request.permission());

        return ShareResponse.from(shareRepository.save(share));
    }

    @Transactional
    public void revokeShare(UUID shareId, UUID ownerId) {

        SnippetShare share = shareRepository
                .findByIdAndOwnerId(shareId, ownerId)
                .orElseThrow(() ->
                        new SnippetShareNotFoundException("Share not found")
                );

        shareRepository.delete(share);
    }

    @Transactional(readOnly = true)
    public SharedSnippetResponse getSharedSnippet(
            UUID snippetId,
            UUID recipientId
    ) {

        SnippetShare share = shareRepository
                .findBySnippetIdAndRecipientId(snippetId, recipientId)
                .orElseThrow(() ->
                        new SnippetShareNotFoundException("Shared snippet not found")
                );

        return new SharedSnippetResponse(
                com.stash.Stash_Backend.snippet.dto.SnippetResponse
                        .from(share.getSnippet()),
                share.getPermission().name(),
                share.getOwner().getEmail()
        );
    }
}
