package com.enelrith.execonomy.finance.account;

import com.enelrith.execonomy.finance.account.dto.BankAccountDto;
import com.enelrith.execonomy.finance.account.dto.CreateBankAccountRequest;
import com.enelrith.execonomy.finance.account.dto.UpdateBankAccountRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/bank-accounts")
@Tag(name = "Bank Accounts")
public class BankAccountController {
    private final BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @Operation(description = "Creates a bank account for the authenticated user")
    @ApiResponse(responseCode = "201", description = "Bank account created")
    @ApiResponse(responseCode = "400", description = "Invalid content in the request body")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "403", description = "Missing or invalid csrf token")
    @ApiResponse(responseCode = "404", description = "User not found")
    @ApiResponse(responseCode = "409", description = "A bank account with this name already exists")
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

    @Operation(description = "Retrieves one bank account belonging to the authenticated user")
    @ApiResponse(responseCode = "200", description = "Bank account retrieved")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "404", description = "Bank account not found")
    @GetMapping("/{id}")
    public ResponseEntity<BankAccountDto> getBankAccount(@PathVariable Long id,
                                                         @AuthenticationPrincipal UserDetails user) {
        var bankAccountDto = bankAccountService.getBankAccount(id, user.getUsername());

        return ResponseEntity.ok(bankAccountDto);
    }

    @Operation(description = "Retrieves all bank accounts belonging to the authenticated user")
    @ApiResponse(responseCode = "200", description = "Bank accounts retrieved")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @GetMapping
    public ResponseEntity<List<BankAccountDto>> getAllBankAccounts(@AuthenticationPrincipal UserDetails user) {
        var bankAccountDtos = bankAccountService.getAllBankAccounts(user.getUsername());

        return ResponseEntity.ok(bankAccountDtos);
    }

    @Operation(description = "Renames a bank account belonging to the authenticated user")
    @ApiResponse(responseCode = "200", description = "Bank account updated")
    @ApiResponse(responseCode = "400", description = "Invalid content in the request body")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "403", description = "Missing or invalid csrf token")
    @ApiResponse(responseCode = "404", description = "Bank account not found")
    @ApiResponse(responseCode = "409", description = "A bank account with this name already exists")
    @PutMapping("/{id}")
    public ResponseEntity<BankAccountDto> updateBankAccount(@PathVariable Long id,
                                                            @Valid @RequestBody UpdateBankAccountRequest request,
                                                            @AuthenticationPrincipal UserDetails user) {
        var bankAccountDto = bankAccountService.updateBankAccount(id, request, user.getUsername());

        return ResponseEntity.ok(bankAccountDto);
    }

    @Operation(description = "Archives a bank account belonging to the authenticated user")
    @ApiResponse(responseCode = "204", description = "Bank account archived")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "403", description = "Missing or invalid csrf token")
    @ApiResponse(responseCode = "404", description = "Bank account not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archiveBankAccount(@PathVariable Long id,
                                                   @AuthenticationPrincipal UserDetails user) {
        bankAccountService.archiveBankAccount(id, user.getUsername());

        return ResponseEntity.noContent().build();
    }
}
