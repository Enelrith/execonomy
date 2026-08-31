package com.enelrith.execonomy.finance.budget;

import com.enelrith.execonomy.finance.budget.dto.BudgetDto;
import com.enelrith.execonomy.finance.budget.dto.SetBudgetRequest;
import com.enelrith.execonomy.finance.transaction.TransactionCategory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Budgets")
public class BudgetController {
    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @Operation(description = "Retrieves the monthly budgets for a bank account belonging to the authenticated user")
    @ApiResponse(responseCode = "200", description = "Budgets retrieved")
    @ApiResponse(responseCode = "400", description = "Invalid month parameter")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "404", description = "Bank account not found")
    @GetMapping
    public ResponseEntity<List<BudgetDto>> getBudgets(
            @PathVariable Long bankAccountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(budgetService.getBudgets(bankAccountId, month, user.getUsername()));
    }

    @Operation(description = "Creates or updates a monthly category budget for a bank account")
    @ApiResponse(responseCode = "200", description = "Budget created or updated")
    @ApiResponse(responseCode = "400", description = "Invalid content in the request body")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "403", description = "Missing or invalid csrf token")
    @ApiResponse(responseCode = "404", description = "Bank account not found")
    @ApiResponse(responseCode = "409", description = "The request conflicts with existing budget data")
    @PutMapping
    public ResponseEntity<BudgetDto> setBudget(@PathVariable Long bankAccountId,
                                               @Valid @RequestBody SetBudgetRequest request,
                                               @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(budgetService.setBudget(bankAccountId, request, user.getUsername()));
    }

    @Operation(description = "Deletes a monthly category budget from a bank account")
    @ApiResponse(responseCode = "204", description = "Budget deleted")
    @ApiResponse(responseCode = "400", description = "Invalid month or category parameter")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "403", description = "Missing or invalid csrf token")
    @ApiResponse(responseCode = "404", description = "Bank account or budget not found")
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
