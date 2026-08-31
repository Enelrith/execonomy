package com.enelrith.execonomy.finance.transaction;

import com.enelrith.execonomy.finance.transaction.dto.AddTransactionRequest;
import com.enelrith.execonomy.finance.transaction.dto.TransactionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Operation(description = "Adds a transaction to a bank account belonging to the authenticated user")
    @ApiResponse(responseCode = "201", description = "Transaction created")
    @ApiResponse(responseCode = "400", description = "Invalid content in the request body")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "403", description = "Missing or invalid csrf token")
    @ApiResponse(responseCode = "404", description = "Bank account not found")
    @PostMapping("/bank-accounts/{bankAccountId}")
    public ResponseEntity<TransactionDto> addTransaction(@Valid @RequestBody AddTransactionRequest request,
                                                         @PathVariable Long bankAccountId,
                                                         @AuthenticationPrincipal UserDetails user) {
        var transactionDto = transactionService.addTransaction(request, bankAccountId, user.getUsername());
        var uri = UriComponentsBuilder
                .fromUriString("/api/transactions")
                .pathSegment(transactionDto.id().toString())
                .build()
                .toUri();
        return ResponseEntity.created(uri).body(transactionDto);
    }

    @Operation(description = "Retrieves a page of transactions from a bank account belonging to the authenticated user")
    @ApiResponse(responseCode = "200", description = "Transactions retrieved")
    @ApiResponse(responseCode = "400", description = "Invalid pagination or sorting parameters")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "404", description = "Bank account not found")
    @GetMapping("/bank-accounts/{bankAccountId}")
    public ResponseEntity<Page<TransactionDto>> getAllTransactions(@PathVariable Long bankAccountId,
                                                                   @PageableDefault(
                                                                           size = 20,
                                                                           sort = {"occurredAt", "id"},
                                                                           direction = Sort.Direction.DESC
                                                                   ) Pageable pageable,
                                                                   @AuthenticationPrincipal UserDetails user) {
        var transactionDtosPage = transactionService.getAllTransactions(bankAccountId, pageable, user.getUsername());

        return ResponseEntity.ok(transactionDtosPage);
    }

    @Operation(description = "Updates a transaction belonging to the authenticated user")
    @ApiResponse(responseCode = "200", description = "Transaction updated")
    @ApiResponse(responseCode = "400", description = "Invalid content in the request body")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "403", description = "Missing or invalid csrf token")
    @ApiResponse(responseCode = "404", description = "Transaction not found")
    @PutMapping("/{id}")
    public ResponseEntity<TransactionDto> updateTransaction(@PathVariable Long id,
                                                            @Valid @RequestBody AddTransactionRequest request,
                                                            @AuthenticationPrincipal UserDetails user) {
        var transactionDto = transactionService.updateTransaction(id, request, user.getUsername());

        return ResponseEntity.ok(transactionDto);
    }

    @Operation(description = "Deletes a transaction belonging to the authenticated user")
    @ApiResponse(responseCode = "204", description = "Transaction deleted")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "403", description = "Missing or invalid csrf token")
    @ApiResponse(responseCode = "404", description = "Transaction not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id,
                                                  @AuthenticationPrincipal UserDetails user) {
        transactionService.deleteTransaction(id, user.getUsername());

        return ResponseEntity.noContent().build();
    }
}
