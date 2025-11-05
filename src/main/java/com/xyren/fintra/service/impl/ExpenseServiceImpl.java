package com.xyren.fintra.service.impl;

import com.fasterxml.jackson.databind.deser.BuilderBasedDeserializer;
import com.xyren.fintra.entity.Category;
import com.xyren.fintra.entity.Expense;
import com.xyren.fintra.entity.User;
import com.xyren.fintra.repository.ExpenseRepository;
import com.xyren.fintra.service.CategoryService;
import com.xyren.fintra.service.EmailService;
import com.xyren.fintra.service.ExpenseService;
import com.xyren.fintra.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final EmailService emailService;
    private final UserService userService;
    private final CategoryService categoryService;

    @Autowired
    public ExpenseServiceImpl(ExpenseRepository expenseRepository, EmailService emailService, UserService userService, CategoryService categoryService) {
        this.expenseRepository = expenseRepository;
        this.emailService = emailService;
        this.userService = userService;
        this.categoryService = categoryService;
    }

    @Override
    public Expense createExpense(Expense expense) {
        User user = userService.getUserById(expense.getUserId())
                               .orElseThrow(() -> new RuntimeException("User not found with id " + expense.getUserId()));
        Category category = categoryService.getCategoryById(expense.getCategoryId())
                        .orElseThrow(() -> new RuntimeException("Category not found with id " + expense.getCategoryId()));

        // Get first and last date of current month
        ZoneId zone = ZoneId.of("Asia/Kolkata");
        LocalDate now = LocalDate.now(zone);

        Date startOfMonth = Date.from(
                now.withDayOfMonth(1).atStartOfDay(zone).toInstant()
        );

        Date endOfMonth = Date.from(
                now.plusMonths(1).withDayOfMonth(1).atStartOfDay(zone).toInstant()
        ); // exclusive bound → first day of next month at 00:00

        // Get total spent in this category in current month
        Double oldTotal = getTotalExpenseByUserAndCategoryBetweenDates(
                expense.getUserId(),
                expense.getCategoryId(),
                startOfMonth,
                endOfMonth
        );
        Double currentTotal = oldTotal + expense.getAmount();
        Double categoryBudget = category.getBudget();
        if(currentTotal > categoryBudget && oldTotal <= categoryBudget) {
            emailService.sendBudgetExceededEmail(user.getEmail(), category.getName(), categoryBudget, currentTotal);
        }
        expense.setCreatedAt(new Date());
        expense.setUpdatedAt(new Date());
        return expenseRepository.save(expense);
    }

    @Override
    public Optional<Expense> getExpenseById(String id) {
        return expenseRepository.findById(id);
    }

    @Override
    public List<Expense> getExpensesByUser(String userId) {
        return expenseRepository.findByUserId(userId, getExpenseSortOrder());
    }

    @Override
    public List<Expense> getExpensesByUserAndDateRange(String userId, Date startDate, Date endDate) {
        return expenseRepository.findByUserIdAndDateBetween(userId, startDate, endDate, getExpenseSortOrder());
    }

    @Override
    public List<Expense> getExpensesByUserAndCategory(String userId, String categoryId) {
        return expenseRepository.findByUserIdAndCategoryId(userId, categoryId, getExpenseSortOrder());
    }

    @Override
    public List<Expense> getExpensesByUserAndCategoryAndDateRange(String userId, String categoryId, Date startDate, Date endDate) {
        return expenseRepository.findByUserIdAndCategoryIdAndDateBetween(userId, categoryId, startDate, endDate, getExpenseSortOrder());
    }

    @Override
    public Double getTotalExpenseByUserAndCategoryBetweenDates(String userId, String categoryId, Date startDate, Date endDate) {
        Double total = expenseRepository.sumAmountByUserAndCategoryBetweenDates(userId, categoryId, startDate, endDate);
        return total != null ? total : 0;
    }

    @Override
    public Expense updateExpense(String id, Expense updatedExpense) {
        return expenseRepository.findById(id).map(expense -> {
            expense.setUserId(updatedExpense.getUserId());
            expense.setCategoryId(updatedExpense.getCategoryId());
            expense.setAmount(updatedExpense.getAmount());
            expense.setDescription(updatedExpense.getDescription());
            expense.setDate(updatedExpense.getDate());
            expense.setUpdatedAt(new Date());
            return expenseRepository.save(expense);
        }).orElseThrow(() -> new RuntimeException("Expense not found with id: " + id));
    }

    @Override
    public void deleteExpense(String id) {
        expenseRepository.deleteById(id);
    }

    @Override
    public void deleteExpensesByUserAndCategory(String userId, String categoryId) {
        expenseRepository.deleteByUserIdAndCategoryId(userId, categoryId);
    }

    private Sort getExpenseSortOrder() {
        return Sort.by(Sort.Order.desc("updatedAt"));
    }
}
