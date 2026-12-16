package com.fintrack.service;

import com.fintrack.dto.CategoryResponse;
import com.fintrack.dto.CreateCategoryRequest;
import com.fintrack.entity.Category;
import com.fintrack.entity.User;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            UserRepository userRepository) {

        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // CREATE CATEGORY
    // =========================================================

    public CategoryResponse create(
            String email,
            CreateCategoryRequest request) {

        User user = getUser(email);

        /*
         * Prevent duplicate category names
         * for the same user.
         */
        if (categoryRepository.existsByNameAndUserId(
                request.getName(),
                user.getId())) {

            throw new BadRequestException(
                    "Category with this name already exists"
            );
        }

        Category category = new Category();

        category.setName(request.getName());
        category.setType(request.getType());
        category.setUser(user);

        Category savedCategory =
                categoryRepository.save(category);

        return mapToResponse(savedCategory);
    }

    // =========================================================
    // GET CATEGORIES
    // =========================================================

    public List<CategoryResponse> getCategories(
            String email) {

        User user = getUser(email);

        return categoryRepository
                .findByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // FIND USER
    // =========================================================

    private User getUser(String email) {

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));
    }

    // =========================================================
    // ENTITY → DTO
    // =========================================================

    private CategoryResponse mapToResponse(
            Category category) {

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getType()
        );
    }
}