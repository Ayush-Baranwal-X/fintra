package com.xyren.fintra.repository;

import com.xyren.fintra.entity.Expense;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Date;
import java.util.List;

public interface ExpenseRepository extends MongoRepository<Expense, String> {

    List<Expense> findByUserId(String userId, Sort sort);

    List<Expense> findByUserIdAndCategoryId(String userId, String categoryId, Sort sort);

    List<Expense> findByUserIdAndDateBetween(
            String userId, Date startDate, Date endDate, Sort sort);

    List<Expense> findByUserIdAndCategoryIdAndDateBetween(
            String userId, String categoryId, Date startDate, Date endDate, Sort sort);

    @Aggregation(pipeline = {
            "{ $match: { userId: ?0, categoryId: ?1, date: { $gte: ?2, $lte: ?3 } } }",
            "{ $group: { _id: null, totalAmount: { $sum: '$amount' } } }"
    })
    Double sumAmountByUserAndCategoryBetweenDates(String userId, String categoryId, Date start, Date end);

    void deleteByUserIdAndCategoryId(String userId, String categoryId);
}
