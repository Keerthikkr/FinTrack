package com.fintrack.controller;

import com.fintrack.dto.CategoryResponse;
import com.fintrack.dto.CreateCategoryRequest;
import com.fintrack.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(
            CategoryService categoryService) {

        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreateCategoryRequest request) {

        CategoryResponse response =
                categoryService.create(
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getCategories(
            Authentication authentication) {

        return ResponseEntity.ok(
                categoryService.getCategories(
                        authentication.getName()
                )
        );
    }
}