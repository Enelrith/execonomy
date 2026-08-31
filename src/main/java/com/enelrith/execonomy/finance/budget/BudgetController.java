package com.enelrith.execonomy.finance.budget;

import com.enelrith.execonomy.finance.budget.dto.BudgetDto;
import com.enelrith.execonomy.finance.budget.dto.SetBudgetRequest;
import com.enelrith.execonomy.finance.transaction.TransactionCategory;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bank-accounts/{bankAccountId}/budgets")
public class BudgetController {
    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public ResponseEntity<List<BudgetDto>> getBudgets(
            @PathVariable Long bankAccountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(budgetService.getBudgets(bankAccountId, month, user.getUsername()));
    }

    @PutMapping
    public ResponseEntity<BudgetDto> setBudget(@PathVariable Long bankAccountId,
                                               @Valid @RequestBody SetBudgetRequest request,
                                               @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(budgetService.setBudget(bankAccountId, request, user.getUsername()));
    }

    @DeleteMapping("/{category}")
    public ResponseEntity<Void> deleteBudget(
            @PathVariable Long bankAccountId,
            @PathVariable TransactionCategory category,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month,
            @AuthenticationPrincipal UserDetails user) {
        budgetService.deleteBudget(bankAccountId, month, category, user.getUsername());
        return ResponseEntity.noContent().build();
    }
}
