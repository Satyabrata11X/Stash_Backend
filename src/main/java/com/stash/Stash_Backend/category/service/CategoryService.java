
package com.stash.Stash_Backend.category.service;

import com.stash.Stash_Backend.category.dto.CategoryResponse;
import com.stash.Stash_Backend.category.dto.CreateCategoryRequest;
import com.stash.Stash_Backend.category.dto.UpdateCategoryRequest;
import com.stash.Stash_Backend.category.entity.Category;
import com.stash.Stash_Backend.category.repository.CategoryRepository;

import com.stash.Stash_Backend.common.exception.CategoryAlreadyExistsException;
import com.stash.Stash_Backend.common.exception.CategoryNotFoundException;
import com.stash.Stash_Backend.common.exception.UserNotFoundException;

import com.stash.Stash_Backend.user.entity.User;
import com.stash.Stash_Backend.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            UserRepository userRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CategoryResponse createCategory(
            UUID userId,
            CreateCategoryRequest request
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        String name = request.name().trim();

        if (categoryRepository.existsByUserIdAndNameIgnoreCase(
                userId, name
        )) {
            throw new CategoryAlreadyExistsException(
                    "Category already exists"
            );
        }

        Category category = new Category();

        category.setUser(user);
        category.setName(name);
        category.setDescription(request.description());

        Category saved = categoryRepository.save(category);

        return CategoryResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getMyCategories(UUID userId) {

        return categoryRepository.findAllByUserId(userId)
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(
            UUID categoryId,
            UUID userId
    ) {

        Category category = categoryRepository
                .findByIdAndUserId(categoryId, userId)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found")
                );

        return CategoryResponse.from(category);
    }

    @Transactional
    public CategoryResponse updateCategory(
            UUID categoryId,
            UUID userId,
            UpdateCategoryRequest request
    ) {

        Category category = categoryRepository
                .findByIdAndUserId(categoryId, userId)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found")
                );

        String name = request.name().trim();

        if (categoryRepository.existsByUserIdAndNameIgnoreCaseAndIdNot(
                userId, name, categoryId
        )) {
            throw new CategoryAlreadyExistsException(
                    "Category already exists"
            );
        }

        category.setName(name);
        category.setDescription(request.description());

        Category updated = categoryRepository.save(category);

        return CategoryResponse.from(updated);
    }

    @Transactional
    public void deleteCategory(
            UUID categoryId,
            UUID userId
    ) {

        Category category = categoryRepository
                .findByIdAndUserId(categoryId, userId)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found")
                );

        categoryRepository.delete(category);
    }
}
