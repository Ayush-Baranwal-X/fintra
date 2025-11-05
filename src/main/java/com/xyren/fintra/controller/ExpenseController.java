package com.xyren.fintra.controller;

import com.xyren.fintra.entity.Expense;
import com.xyren.fintra.service.ExpenseService;
import com.xyren.fintra.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/expense")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final UserService userService;

    @Autowired
    public ExpenseController(ExpenseService expenseService, UserService userService) {
        this.expenseService = expenseService;
        this.userService = userService;
    }

    // Get all expenses for current user
    @GetMapping
    public ResponseEntity<List<Expense>> getAllExpenses() {
        String userId = getCurrentUserId();
        List<Expense> expenses = expenseService.getExpensesByUser(userId);
        expenses.reversed();
        return ResponseEntity.ok(expenses);
    }

    // Get expenses by category + date range
    @GetMapping("/range")
    public ResponseEntity<List<Expense>> getExpensesByUserAndDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        String userId = getCurrentUserId();
        Date start = Date.from(startDate.atStartOfDay(ZoneId.of("Asia/Kolkata")).toInstant());
        Date end = Date.from(endDate.plusDays(1).atStartOfDay(ZoneId.of("Asia/Kolkata")).toInstant());
        List<Expense> expenses = expenseService.getExpensesByUserAndDateRange(
                userId, start, end);
        return ResponseEntity.ok(expenses);
    }

    // Get expenses by category
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Expense>> getExpensesByCategory(@PathVariable String categoryId) {
        String userId = getCurrentUserId();
        List<Expense> expenses = expenseService.getExpensesByUserAndCategory(userId, categoryId);
        return ResponseEntity.ok(expenses);
    }

    // Get expenses by category + date range
    @GetMapping("/category/{categoryId}/range")
    public ResponseEntity<List<Expense>> getExpensesByCategoryAndDateRange(
            @PathVariable String categoryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        String userId = getCurrentUserId();
        Date start = Date.from(startDate.atStartOfDay(ZoneId.of("Asia/Kolkata")).toInstant());
        Date end = Date.from(endDate.plusDays(1).atStartOfDay(ZoneId.of("Asia/Kolkata")).toInstant());
        List<Expense> expenses = expenseService.getExpensesByUserAndCategoryAndDateRange(
                userId, categoryId, start, end);
        return ResponseEntity.ok(expenses);
    }

    // Get total expense for category + date range
    @GetMapping("/category/{categoryId}/total")
    public ResponseEntity<Double> getTotalByCategoryAndDateRange(
            @PathVariable String categoryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        String userId = getCurrentUserId();
        Date start = Date.from(startDate.atStartOfDay(ZoneId.of("Asia/Kolkata")).toInstant());
        Date end = Date.from(endDate.plusDays(1).atStartOfDay(ZoneId.of("Asia/Kolkata")).toInstant());
        Double total = expenseService.getTotalExpenseByUserAndCategoryBetweenDates(
                userId, categoryId, start, end);
        return ResponseEntity.ok(total != null ? total : 0.0);
    }

    // Get expense by ID
    @GetMapping("/{id}")
    public ResponseEntity<Expense> getExpenseById(@PathVariable String id) {
        String userId = getCurrentUserId();
        Optional<Expense> expense = expenseService.getExpenseById(id);
        if (expense.isPresent() && expense.get().getUserId().equals(userId)) {
            return ResponseEntity.ok(expense.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    // Create a new expense
    @PostMapping
    public ResponseEntity<Expense> createExpense(@RequestBody Expense expense) {
        String userId = getCurrentUserId();
        expense.setUserId(userId);
        LocalDate localDate = expense.getDate().toInstant().atZone(ZoneId.of("Asia/Kolkata")).toLocalDate();
        Date startOfDayIST = Date.from(localDate.atStartOfDay(ZoneId.of("Asia/Kolkata")).toInstant());
        expense.setDate(startOfDayIST);
        Expense created = expenseService.createExpense(expense);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Update existing expense
    @PutMapping("/{id}")
    public ResponseEntity<Expense> updateExpense(
            @PathVariable String id,
            @RequestBody Expense updatedExpense) {
        String userId = getCurrentUserId();
        Optional<Expense> existing = expenseService.getExpenseById(id);

        if (existing.isPresent() && existing.get().getUserId().equals(userId)) {
            updatedExpense.setUserId(userId); // ensure ownership
            Expense saved = expenseService.updateExpense(id, updatedExpense);
            return ResponseEntity.ok(saved);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    // Delete expense
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable String id) {
        String userId = getCurrentUserId();
        Optional<Expense> existing = expenseService.getExpenseById(id);

        if (existing.isPresent() && existing.get().getUserId().equals(userId)) {
            expenseService.deleteExpense(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    // Helper: get logged-in user's ID from username
    private String getCurrentUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.getUserByUserName(username)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }
}
