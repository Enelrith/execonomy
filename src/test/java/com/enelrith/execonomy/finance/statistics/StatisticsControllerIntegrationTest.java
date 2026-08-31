package com.enelrith.execonomy.finance.statistics;

import com.enelrith.execonomy.TestcontainersConfiguration;
import com.enelrith.execonomy.finance.account.BankAccount;
import com.enelrith.execonomy.finance.account.BankAccountRepository;
import com.enelrith.execonomy.finance.account.CurrencyCode;
import com.enelrith.execonomy.finance.budget.Budget;
import com.enelrith.execonomy.finance.budget.BudgetRepository;
import com.enelrith.execonomy.finance.transaction.*;
import com.enelrith.execonomy.user.User;
import com.enelrith.execonomy.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class StatisticsControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long bankAccountId;
    private BankAccount bankAccount;

    @BeforeEach
    void setUp() {
        var user = saveUser("test@email.com");
        bankAccount = bankAccountRepository.saveAndFlush(new BankAccount(
                "test", new BigDecimal("1000.00"), CurrencyCode.EUR, user));
        bankAccountId = bankAccount.getId();
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void getMonthlyStatistics_withTransactionsAndBudget_returnsTotalsAndBudgetProgress() throws Exception {
        saveTransaction("Salary", new BigDecimal("2000.00"), TransactionType.INCOME,
                TransactionCategory.SALARY, "2026-08-02T10:00:00Z");
        saveTransaction("Groceries", new BigDecimal("120.00"), TransactionType.EXPENSE,
                TransactionCategory.FOOD, "2026-08-03T10:00:00Z");
        saveTransaction("September purchase", new BigDecimal("50.00"), TransactionType.EXPENSE,
                TransactionCategory.FOOD, "2026-09-01T00:00:00Z");
        budgetRepository.saveAndFlush(new Budget(
                LocalDate.of(2026, 8, 1), TransactionCategory.FOOD,
                new BigDecimal("300.00"), bankAccount));

        mockMvc.perform(get(getStatisticsUri()).param("month", "2026-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month").value("2026-08"))
                .andExpect(jsonPath("$.income").value(2000.0))
                .andExpect(jsonPath("$.expenses").value(120.0))
                .andExpect(jsonPath("$.net").value(1880.0))
                .andExpect(jsonPath("$.categories", hasSize(1)))
                .andExpect(jsonPath("$.categories[0].category").value("FOOD"))
                .andExpect(jsonPath("$.categories[0].spent").value(120.0))
                .andExpect(jsonPath("$.categories[0].budget").value(300.0))
                .andExpect(jsonPath("$.categories[0].remaining").value(180.0));
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void getMonthlyStatistics_withNoActivity_returnsZeroTotals() throws Exception {
        mockMvc.perform(get(getStatisticsUri()).param("month", "2026-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.income").value(0))
                .andExpect(jsonPath("$.expenses").value(0))
                .andExpect(jsonPath("$.net").value(0))
                .andExpect(jsonPath("$.categories", hasSize(0)));
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void getMonthlyStatistics_withTimezone_usesLocalMonthBoundaries() throws Exception {
        saveTransaction("Local August purchase", new BigDecimal("50.00"), TransactionType.EXPENSE,
                TransactionCategory.FOOD, "2026-07-31T21:30:00Z");

        mockMvc.perform(get(getStatisticsUri())
                        .param("month", "2026-08")
                        .param("timezone", "Europe/Athens"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expenses").value(50.0));
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void getMonthlyStatistics_acrossDaylightSavingChange_usesEachBoundaryOffset() throws Exception {
        saveTransaction("Local March purchase", new BigDecimal("50.00"), TransactionType.EXPENSE,
                TransactionCategory.FOOD, "2026-02-28T22:30:00Z");
        saveTransaction("Local April purchase", new BigDecimal("70.00"), TransactionType.EXPENSE,
                TransactionCategory.FOOD, "2026-03-31T21:30:00Z");

        mockMvc.perform(get(getStatisticsUri())
                        .param("month", "2026-03")
                        .param("timezone", "Europe/Athens"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expenses").value(50.0));
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void getMonthlyStatistics_withInvalidTimezone_returnsBadRequest() throws Exception {
        mockMvc.perform(get(getStatisticsUri())
                        .param("month", "2026-08")
                        .param("timezone", "Not/A_Timezone"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "other.user@email.com")
    void getMonthlyStatistics_withBankAccountThatBelongsToAnotherUser_returnsNotFound() throws Exception {
        saveUser("other.user@email.com");

        mockMvc.perform(get(getStatisticsUri()).param("month", "2026-08"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void getMonthlyStatistics_withInvalidMonth_returnsBadRequest() throws Exception {
        mockMvc.perform(get(getStatisticsUri()).param("month", "August"))
                .andExpect(status().isBadRequest());
    }

    private void saveTransaction(String description, BigDecimal amount, TransactionType type,
                                 TransactionCategory category, String occurredAt) {
        transactionRepository.saveAndFlush(new Transaction(
                description, null, amount, type, category, Instant.parse(occurredAt), bankAccount));
    }

    private User saveUser(String email) {
        return userRepository.saveAndFlush(new User(
                email, passwordEncoder.encode("123456789012"), "test", "test"));
    }

    private String getStatisticsUri() {
        return "/api/bank-accounts/" + bankAccountId + "/statistics";
    }
}
