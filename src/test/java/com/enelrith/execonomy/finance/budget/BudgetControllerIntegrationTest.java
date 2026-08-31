package com.enelrith.execonomy.finance.budget;

import com.enelrith.execonomy.TestcontainersConfiguration;
import com.enelrith.execonomy.finance.account.BankAccount;
import com.enelrith.execonomy.finance.account.BankAccountRepository;
import com.enelrith.execonomy.finance.account.CurrencyCode;
import com.enelrith.execonomy.finance.budget.dto.SetBudgetRequest;
import com.enelrith.execonomy.finance.transaction.TransactionCategory;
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
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class BudgetControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JsonMapper jsonMapper;

    private Long bankAccountId;
    private static final LocalDate MONTH = LocalDate.of(2026, 8, 1);

    @BeforeEach
    void setUp() {
        var user = saveUser("test@email.com");
        bankAccountId = bankAccountRepository.saveAndFlush(new BankAccount(
                "test", new BigDecimal("1000.10"), CurrencyCode.EUR, user)).getId();
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void setBudget_withValidRequest_returnsOk() throws Exception {
        var request = buildTestSetBudgetRequest(new BigDecimal("300.00"));

        mockMvc.perform(put(getBudgetsUri())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("FOOD"))
                .andExpect(jsonPath("$.month").value(MONTH.toString()))
                .andExpect(jsonPath("$.amount").value(300.0));
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void setBudget_withSameMonthAndCategory_updatesExistingBudget() throws Exception {
        setBudget(buildTestSetBudgetRequest(new BigDecimal("300.00")));

        mockMvc.perform(put(getBudgetsUri())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(
                                buildTestSetBudgetRequest(new BigDecimal("450.00")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(450.0));

        mockMvc.perform(get(getBudgetsUri()).param("month", MONTH.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @WithMockUser(username = "other.user@email.com")
    void getBudgets_withBankAccountThatBelongsToAnotherUser_returnsNotFound() throws Exception {
        saveUser("other.user@email.com");

        mockMvc.perform(get(getBudgetsUri()).param("month", MONTH.toString()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void deleteBudget_withExistingBudget_returnsNoContent() throws Exception {
        setBudget(buildTestSetBudgetRequest(new BigDecimal("300.00")));

        mockMvc.perform(delete(getBudgetsUri() + "/FOOD")
                        .param("month", MONTH.toString())
                        .with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(getBudgetsUri()).param("month", MONTH.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void setBudget_withInvalidAmount_returnsBadRequest() throws Exception {
        mockMvc.perform(put(getBudgetsUri())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(
                                buildTestSetBudgetRequest(BigDecimal.ZERO))))
                .andExpect(status().isBadRequest());
    }

    private void setBudget(SetBudgetRequest request) throws Exception {
        mockMvc.perform(put(getBudgetsUri())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    private SetBudgetRequest buildTestSetBudgetRequest(BigDecimal amount) {
        return new SetBudgetRequest(MONTH, TransactionCategory.FOOD, amount);
    }

    private User saveUser(String email) {
        return userRepository.saveAndFlush(new User(
                email, passwordEncoder.encode("123456789012"), "test", "test"));
    }

    private String getBudgetsUri() {
        return "/api/bank-accounts/" + bankAccountId + "/budgets";
    }
}
