package com.enelrith.execonomy.finance.transaction;

import com.enelrith.execonomy.TestcontainersConfiguration;
import com.enelrith.execonomy.finance.account.BankAccount;
import com.enelrith.execonomy.finance.account.BankAccountRepository;
import com.enelrith.execonomy.finance.account.CurrencyCode;
import com.enelrith.execonomy.finance.transaction.dto.AddTransactionRequest;
import com.enelrith.execonomy.user.User;
import com.enelrith.execonomy.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(value = TestcontainersConfiguration.class)
@Transactional
class TransactionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JsonMapper jsonMapper;

    private static final String TRANSACTIONS_URI = "/api/transactions";

    private Long bankAccountId;
    private BankAccount bankAccount;

    @BeforeEach
    void setUp() {
        var savedUser = saveUser("test@email.com");
        bankAccount = saveBankAccount(savedUser);

        bankAccountId = bankAccount.getId();
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void addTransaction_withValidRequest_returnsCreated() throws Exception {
        var request = buildTestAddTransactionRequest();

        mockMvc.perform(post(getAddTransactionUri())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.description").value(request.description()))
                .andExpect(jsonPath("$.counterparty").value(request.counterparty()))
                .andExpect(jsonPath("$.amount").value("1000.1"))
                .andExpect(jsonPath("$.type").value(request.type().name()))
                .andExpect(jsonPath("$.category").value(request.category().name()))
                .andExpect(jsonPath("$.occurredAt").value(request.occurredAt().toString()));
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void addTransaction_withInvalidRequest_returnsBadRequest() throws Exception {
        var request = new AddTransactionRequest("", "test",
                BigDecimal.ZERO, TransactionType.INCOME, Instant.now()
        );

        mockMvc.perform(post(getAddTransactionUri())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addTransaction_withUnauthenticatedUser_returnsUnauthorized() throws Exception {
        mockMvc.perform(post(getAddTransactionUri())
                        .with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void addTransaction_withNoCsrf_returnsForbidden() throws Exception {
        mockMvc.perform(post(getAddTransactionUri()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void addTransaction_withMissingBankAccount_returnsNotFound() throws Exception {
        var request = buildTestAddTransactionRequest();

        mockMvc.perform(post(TRANSACTIONS_URI + "/bank-accounts/999")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void getAllTransactions_withExistingTransactions_returnsOk() throws Exception {
        saveTransaction("older transaction", Instant.parse("2026-01-01T10:00:00Z"));
        var newerTransaction = saveTransaction("newer transaction", Instant.parse("2026-02-01T10:00:00Z"));

        mockMvc.perform(get(getAllTransactionsUri())
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(newerTransaction.getId()))
                .andExpect(jsonPath("$.content[0].description").value(newerTransaction.getDescription()))
                .andExpect(jsonPath("$.content[0].counterparty").value(newerTransaction.getCounterparty()))
                .andExpect(jsonPath("$.content[0].amount").value(newerTransaction.getAmount().doubleValue()))
                .andExpect(jsonPath("$.content[0].type").value(newerTransaction.getType().name()))
                .andExpect(jsonPath("$.content[0].category").value(newerTransaction.getCategory().name()))
                .andExpect(jsonPath("$.content[0].occurredAt").value(newerTransaction.getOccurredAt().toString()))
                .andExpect(jsonPath("$.page.size").value(1))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.page.totalPages").value(2));
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void getAllTransactions_withNoTransactions_returnsOkAndEmptyPage() throws Exception {
        mockMvc.perform(get(getAllTransactionsUri()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void getAllTransactions_withMissingBankAccount_returnsNotFound() throws Exception {
        mockMvc.perform(get(TRANSACTIONS_URI + "/bank-accounts/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "other.user@email.com")
    void getAllTransactions_withBankAccountThatBelongsToAnotherUser_returnsNotFound() throws Exception {
        saveUser("other.user@email.com");

        mockMvc.perform(get(getAllTransactionsUri()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllTransactions_withUnauthenticatedUser_returnsUnauthorized() throws Exception {
        mockMvc.perform(get(getAllTransactionsUri()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void updateTransaction_withValidRequest_returnsOkAndUpdatesBalance() throws Exception {
        var existingTransaction = transactionService.addTransaction(
                buildTestAddTransactionRequest(), bankAccountId, "test@email.com");
        var request = new AddTransactionRequest(
                "updated", "updated", new BigDecimal("200.20"),
                TransactionType.EXPENSE, Instant.parse("2026-03-01T10:00:00Z")
        );

        mockMvc.perform(put(TRANSACTIONS_URI + "/" + existingTransaction.id())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(existingTransaction.id()))
                .andExpect(jsonPath("$.description").value(request.description()))
                .andExpect(jsonPath("$.amount").value(request.amount().doubleValue()))
                .andExpect(jsonPath("$.type").value(request.type().name()));

        assertEquals(
                new BigDecimal("799.90"),
                bankAccountRepository.findById(bankAccountId).orElseThrow().getBalance()
        );
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void deleteTransaction_withExistingTransaction_returnsNoContentAndUpdatesBalance() throws Exception {
        var existingTransaction = transactionService.addTransaction(
                buildTestAddTransactionRequest(), bankAccountId, "test@email.com");

        mockMvc.perform(delete(TRANSACTIONS_URI + "/" + existingTransaction.id())
                        .with(csrf()))
                .andExpect(status().isNoContent());

        assertTrue(transactionRepository.findById(existingTransaction.id()).isEmpty());
        assertEquals(
                new BigDecimal("1000.10"),
                bankAccountRepository.findById(bankAccountId).orElseThrow().getBalance()
        );
    }

    @Test
    @WithMockUser(username = "other.user@email.com")
    void updateTransaction_withTransactionThatBelongsToAnotherUser_returnsNotFound() throws Exception {
        saveUser("other.user@email.com");
        var existingTransaction = transactionService.addTransaction(
                buildTestAddTransactionRequest(), bankAccountId, "test@email.com");

        mockMvc.perform(put(TRANSACTIONS_URI + "/" + existingTransaction.id())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(buildTestAddTransactionRequest())))
                .andExpect(status().isNotFound());
    }

    private User saveUser(String email) {
        var user = new User(
                email, passwordEncoder.encode("123456789012"),
                "test", "test"
        );

        return userRepository.saveAndFlush(user);
    }

    private BankAccount saveBankAccount(User user) {
        var bankAccountToSave = new BankAccount(
                "test", new BigDecimal("1000.10"),
                CurrencyCode.EUR, user
        );

        return bankAccountRepository.saveAndFlush(bankAccountToSave);
    }

    private Transaction saveTransaction(String description, Instant occurredAt) {
        var transaction = new Transaction(
                description, "test", new BigDecimal("1000.10"),
                TransactionType.INCOME, occurredAt, bankAccount
        );

        return transactionRepository.saveAndFlush(transaction);
    }

    private AddTransactionRequest buildTestAddTransactionRequest() {
        return new AddTransactionRequest("test", "test",
                new BigDecimal("1000.10"), TransactionType.INCOME, Instant.now()
        );
    }

    private String getAddTransactionUri() {
        return TRANSACTIONS_URI + "/bank-accounts/" + bankAccountId;
    }

    private String getAllTransactionsUri() {
        return TRANSACTIONS_URI + "/bank-accounts/" + bankAccountId;
    }
}
