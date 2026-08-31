package com.enelrith.execonomy.finance.transaction;

import com.enelrith.execonomy.finance.transaction.dto.AddTransactionRequest;
import com.enelrith.execonomy.finance.transaction.dto.TransactionDto;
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
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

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

    @PutMapping("/{id}")
    public ResponseEntity<TransactionDto> updateTransaction(@PathVariable Long id,
                                                            @Valid @RequestBody AddTransactionRequest request,
                                                            @AuthenticationPrincipal UserDetails user) {
        var transactionDto = transactionService.updateTransaction(id, request, user.getUsername());

        return ResponseEntity.ok(transactionDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id,
                                                  @AuthenticationPrincipal UserDetails user) {
        transactionService.deleteTransaction(id, user.getUsername());

        return ResponseEntity.noContent().build();
    }
}
