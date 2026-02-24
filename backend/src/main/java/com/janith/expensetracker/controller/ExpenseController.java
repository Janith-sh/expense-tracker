package com.janith.expensetracker.controller;

import com.janith.expensetracker.dto.ExpenseRequest;
import com.janith.expensetracker.dto.ExpenseResponse;
import com.janith.expensetracker.entity.Expense;
import com.janith.expensetracker.entity.User;
import com.janith.expensetracker.service.ExpenseService;
import com.janith.expensetracker.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final UserService userService;

    public ExpenseController(ExpenseService expenseService, UserService userService) {
        this.expenseService = expenseService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<?> addExpense(@RequestBody ExpenseRequest request, Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Expense expense = new Expense();
            expense.setTitle(request.getTitle());
            expense.setAmount(request.getAmount());
            expense.setCategory(request.getCategory());
            expense.setDate(LocalDate.parse(request.getDate()));
            expense.setUserId(user.getId());

            Expense savedExpense = expenseService.save(expense);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ExpenseResponse.fromEntity(savedExpense));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to add expense: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllExpenses(Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            List<ExpenseResponse> expenses = expenseService.findByUserIdOrderByDateDesc(user.getId())
                    .stream()
                    .map(ExpenseResponse::fromEntity)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(expenses);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch expenses: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getExpenseById(@PathVariable String id, Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Expense expense = expenseService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Expense not found"));

            // Verify the expense belongs to the current user
            if (!expense.getUserId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Access denied"));
            }

            return ResponseEntity.ok(ExpenseResponse.fromEntity(expense));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch expense: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateExpense(@PathVariable String id, 
                                           @RequestBody ExpenseRequest request, 
                                           Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Expense expense = expenseService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Expense not found"));

            // Verify the expense belongs to the current user
            if (!expense.getUserId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Access denied"));
            }

            expense.setTitle(request.getTitle());
            expense.setAmount(request.getAmount());
            expense.setCategory(request.getCategory());
            expense.setDate(LocalDate.parse(request.getDate()));

            Expense updatedExpense = expenseService.save(expense);

            return ResponseEntity.ok(ExpenseResponse.fromEntity(updatedExpense));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update expense: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExpense(@PathVariable String id, Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Expense expense = expenseService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Expense not found"));

            // Verify the expense belongs to the current user
            if (!expense.getUserId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Access denied"));
            }

            expenseService.deleteById(id);

            return ResponseEntity.ok(Map.of("message", "Expense deleted successfully"));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete expense: " + e.getMessage()));
        }
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<?> getExpensesByCategory(@PathVariable String category, Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            List<ExpenseResponse> expenses = expenseService.findByUserIdAndCategory(user.getId(), category)
                    .stream()
                    .map(ExpenseResponse::fromEntity)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(expenses);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch expenses: " + e.getMessage()));
        }
    }
}
