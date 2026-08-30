package com.enelrith.execonomy.finance.account;

import com.enelrith.execonomy.finance.account.dto.BankAccountDto;
import com.enelrith.execonomy.finance.account.dto.CreateBankAccountRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/bank-accounts")
public class BankAccountController {
    private final BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @PostMapping
    public ResponseEntity<BankAccountDto> createBankAccount(@Valid @RequestBody CreateBankAccountRequest request,
                                                            @AuthenticationPrincipal UserDetails user) {
        var bankAccountDto = bankAccountService.createBankAccount(request, user.getUsername());
        var uri = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .pathSegment(bankAccountDto.id().toString())
                .build()
                .toUri();
        return ResponseEntity.created(uri).body(bankAccountDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BankAccountDto> getBankAccount(@PathVariable Long id,
                                                         @AuthenticationPrincipal UserDetails user) {
        var bankAccountDto = bankAccountService.getBankAccount(id, user.getUsername());

        return ResponseEntity.ok(bankAccountDto);
    }

    @GetMapping
    public ResponseEntity<List<BankAccountDto>> getAllBankAccounts(@AuthenticationPrincipal UserDetails user) {
        var bankAccountDtos = bankAccountService.getAllBankAccounts(user.getUsername());

        return ResponseEntity.ok(bankAccountDtos);
    }
}
