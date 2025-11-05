package com.xyren.fintra.repository;

import com.xyren.fintra.entity.Category;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CategoryRepository extends MongoRepository<Category, String> {

    List<Category> findByUserId(String userId);

    // Optional: find a category by name for a specific user
    Category findByUserIdAndName(String userId, String name);
}
