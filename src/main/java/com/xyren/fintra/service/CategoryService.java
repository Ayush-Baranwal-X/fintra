package com.xyren.fintra.service;

import com.xyren.fintra.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {

    Category createCategory(Category category);

    Optional<Category> getCategoryById(String id);

    List<Category> getCategoriesByUserId(String userId);

    Optional<Category> getCategoryByUserIdAndName(String userId, String name);

    Category updateCategory(String id, Category category);

    void deleteCategory(String id);
}
