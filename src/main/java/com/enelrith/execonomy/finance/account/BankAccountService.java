package com.enelrith.execonomy.finance.account;

import com.enelrith.execonomy.common.exception.AlreadyExistsException;
import com.enelrith.execonomy.common.exception.NotFoundException;
import com.enelrith.execonomy.finance.account.dto.BankAccountDto;
import com.enelrith.execonomy.finance.account.dto.CreateBankAccountRequest;
import com.enelrith.execonomy.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BankAccountService {
    private final BankAccountRepository bankAccountRepository;
    private final UserRepository userRepository;

    private static final Logger log = LoggerFactory.getLogger(BankAccountService.class);

    public BankAccountService(BankAccountRepository bankAccountRepository, UserRepository userRepository) {
        this.bankAccountRepository = bankAccountRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BankAccountDto createBankAccount(CreateBankAccountRequest request, String userEmail) {
        var user = userRepository.findByEmail(userEmail).orElseThrow(() -> new NotFoundException("User not found"));
        if (bankAccountRepository.existsByNameIgnoreCaseAndUser_Email(request.name(), userEmail)) {
            throw new AlreadyExistsException("You already have an account with this name");
        }

        var bankAccount = BankAccountMapper.toEntity(request, user);
        var savedBankAccount = bankAccountRepository.saveAndFlush(bankAccount);

        log.info("Created bank account with id: {}", savedBankAccount.getId());

        return BankAccountMapper.toBankAccountDto(savedBankAccount);
    }

    public BankAccountDto getBankAccount(Long bankAccountId, String userEmail) {
        if (!userRepository.existsByEmail(userEmail)) {
            throw new NotFoundException("User not found");
        }

        var bankAccount = bankAccountRepository.findByIdAndUser_Email(bankAccountId, userEmail)
                .orElseThrow(() -> new NotFoundException("Bank account not found"));

        return BankAccountMapper.toBankAccountDto(bankAccount);
    }

    public List<BankAccountDto> getAllBankAccounts(String userEmail) {
        if (!userRepository.existsByEmail(userEmail)) {
            throw new NotFoundException("User not found");
        }
        var bankAccounts = bankAccountRepository.findAllByUser_EmailOrderByUpdatedAtDesc(userEmail);

        return bankAccounts.stream().map(BankAccountMapper::toBankAccountDto).toList();
    }
}
