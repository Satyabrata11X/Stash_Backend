
package com.stash.Stash_Backend.tag.service;

import com.stash.Stash_Backend.common.exception.TagAlreadyExistsException;
import com.stash.Stash_Backend.common.exception.TagNotFoundException;
import com.stash.Stash_Backend.common.exception.UserNotFoundException;

import com.stash.Stash_Backend.tag.dto.CreateTagRequest;
import com.stash.Stash_Backend.tag.dto.UpdateTagRequest;
import com.stash.Stash_Backend.tag.dto.TagResponse;

import com.stash.Stash_Backend.tag.entity.Tag;
import com.stash.Stash_Backend.tag.repository.TagRepository;

import com.stash.Stash_Backend.user.entity.User;
import com.stash.Stash_Backend.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    public TagService(
            TagRepository tagRepository,
            UserRepository userRepository
    ) {
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TagResponse createTag(
            UUID userId,
            CreateTagRequest request
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        String name = request.name().trim();

        if (tagRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new TagAlreadyExistsException("Tag already exists");
        }

        Tag tag = new Tag();
        tag.setUser(user);
        tag.setName(name);
        tag.setDescription(request.description());

        return TagResponse.from(tagRepository.save(tag));
    }

    @Transactional(readOnly = true)
    public List<TagResponse> getMyTags(UUID userId) {

        return tagRepository.findAllByUserId(userId)
                .stream()
                .map(TagResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TagResponse getTagById(UUID tagId, UUID userId) {

        Tag tag = tagRepository.findByIdAndUserId(tagId, userId)
                .orElseThrow(() ->
                        new TagNotFoundException("Tag not found")
                );

        return TagResponse.from(tag);
    }

    @Transactional
    public TagResponse updateTag(
            UUID tagId,
            UUID userId,
            UpdateTagRequest request
    ) {

        Tag tag = tagRepository.findByIdAndUserId(tagId, userId)
                .orElseThrow(() ->
                        new TagNotFoundException("Tag not found")
                );

        String name = request.name().trim();

        if (tagRepository.existsByUserIdAndNameIgnoreCaseAndIdNot(
                userId, name, tagId
        )) {
            throw new TagAlreadyExistsException("Tag already exists");
        }

        tag.setName(name);
        tag.setDescription(request.description());

        return TagResponse.from(tagRepository.save(tag));
    }

    @Transactional
    public void deleteTag(UUID tagId, UUID userId) {

        Tag tag = tagRepository.findByIdAndUserId(tagId, userId)
                .orElseThrow(() ->
                        new TagNotFoundException("Tag not found")
                );

        tagRepository.delete(tag);
    }
}
