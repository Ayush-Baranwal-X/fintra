package com.xyren.fintra.service;

import com.xyren.fintra.entity.Expense;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface ExpenseService {

    Expense createExpense(Expense expense);

    Optional<Expense> getExpenseById(String id);

    List<Expense> getExpensesByUser(String userId);

    List<Expense> getExpensesByUserAndDateRange(String userId, Date startDate, Date endDate);

    List<Expense> getExpensesByUserAndCategory(String userId, String categoryId);

    List<Expense> getExpensesByUserAndCategoryAndDateRange(String userId, String categoryId, Date startDate, Date endDate);

    Double getTotalExpenseByUserAndCategoryBetweenDates(String userId, String categoryId, Date startDate, Date endDate);

    Expense updateExpense(String id, Expense updatedExpense);

    void deleteExpense(String id);

    void deleteExpensesByUserAndCategory(String userId, String categoryId);
}
