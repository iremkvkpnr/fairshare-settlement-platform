package com.irem.fairshare.expense.controller;

import com.irem.fairshare.expense.dto.AddExpenseRequest;
import com.irem.fairshare.expense.dto.ExpenseResponse;
import com.irem.fairshare.expense.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/groups/{groupId}/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse add(@PathVariable UUID groupId,
                               @Valid @RequestBody AddExpenseRequest request) {
        return expenseService.addExpense(groupId, request);
    }

    @GetMapping
    public Page<ExpenseResponse> list(@PathVariable UUID groupId,
                                      @PageableDefault(size = 20) Pageable pageable) {
        return expenseService.listExpenses(groupId, pageable);
    }

    @GetMapping("/{expenseId}")
    public ExpenseResponse get(@PathVariable UUID groupId, @PathVariable UUID expenseId) {
        return expenseService.getExpense(groupId, expenseId);
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> delete(@PathVariable UUID groupId, @PathVariable UUID expenseId) {
        expenseService.deleteExpense(groupId, expenseId);
        return ResponseEntity.noContent().build();
    }
}
