package com.xyren.fintra.controller;

import com.xyren.fintra.entity.Category;
import com.xyren.fintra.service.CategoryService;
import com.xyren.fintra.service.ExpenseService;
import com.xyren.fintra.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/category")
public class CategoryController {

    private final CategoryService categoryService;
    private final ExpenseService expenseService;
    private final UserService userService;

    @Autowired
    public CategoryController(CategoryService categoryService, ExpenseService expenseService, UserService userService) {
        this.categoryService = categoryService;
        this.expenseService = expenseService;
        this.userService = userService;
    }

    /**
     * Get all categories for the current user
     */
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        String userId = getCurrentUserId();
        List<Category> categories = categoryService.getCategoriesByUserId(userId);
        return ResponseEntity.ok(categories);
    }

    /**
     * Get category by ID (only if it belongs to the current user)
     */
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable String id) {
        String userId = getCurrentUserId();
        Optional<Category> category = categoryService.getCategoryById(id);

        if (category.isPresent() && category.get().getUserId().equals(userId)) {
            return ResponseEntity.ok(category.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    /**
     * Get category by name for the current user
     */
    @GetMapping("/byName")
    public ResponseEntity<Category> getCategoryByName(@RequestParam String name) {
        String userId = getCurrentUserId();
        return categoryService.getCategoryByUserIdAndName(userId, name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    /**
     * Create a new category for the current user
     */
    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        String userId = getCurrentUserId();
        category.setUserId(userId);
        category.setCreatedAt(new Date());
        category.setUpdatedAt(new Date());

        Category created = categoryService.createCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Update an existing category (only if it belongs to the current user)
     */
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(
            @PathVariable String id,
            @RequestBody Category updatedCategory) {

        String userId = getCurrentUserId();
        Optional<Category> existing = categoryService.getCategoryById(id);

        if (existing.isPresent() && existing.get().getUserId().equals(userId)) {
            updatedCategory.setUpdatedAt(new Date()); // set update timestamp
            Category saved = categoryService.updateCategory(id, updatedCategory);
            return ResponseEntity.ok(saved);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    /**
     * Delete category (only if it belongs to the current user)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable String id) {
        String userId = getCurrentUserId();
        Optional<Category> existing = categoryService.getCategoryById(id);

        if (existing.isPresent() && existing.get().getUserId().equals(userId)) {
            // Delete all expenses related to category and user
            expenseService.deleteExpensesByUserAndCategory(userId, id);

            // Delete category
            categoryService.deleteCategory(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }


    /**
     * Helper method: get the current logged-in user's ID using username
     */
    private String getCurrentUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.getUserByUserName(username)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }
}
