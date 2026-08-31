package com.enelrith.execonomy.finance.account;

import com.enelrith.execonomy.TestcontainersConfiguration;
import com.enelrith.execonomy.common.exception.NotFoundException;
import com.enelrith.execonomy.finance.account.dto.CreateBankAccountRequest;
import com.enelrith.execonomy.finance.account.dto.UpdateBankAccountRequest;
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
class BankAccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String BANK_ACCOUNTS_URI = "/api/bank-accounts";

    @BeforeEach
    void setUp() {
        saveUser("test@email.com");
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void createBankAccount_withValidRequestAndAuthenticatedUser_returnsCreated() throws Exception {
        var request = buildTestCreateBankAccountRequest();

        mockMvc.perform(post(BANK_ACCOUNTS_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists())
                .andExpect(jsonPath("$.name").value(request.name()))
                .andExpect(jsonPath("$.balance").value(1000.1))
                .andExpect(jsonPath("$.currency").value(request.currency().name()));
    }

    @Test
    void createBankAccount_withValidRequestAndUnauthenticatedUser_returnsUnauthorized() throws Exception {
        var request = buildTestCreateBankAccountRequest();

        mockMvc.perform(post(BANK_ACCOUNTS_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void createBankAccount_withNoCsrf_returnsForbidden() throws Exception {
        var request = buildTestCreateBankAccountRequest();

        mockMvc.perform(post(BANK_ACCOUNTS_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void createBankAccount_withInvalidRequestAndAuthenticatedUser_returnsBadRequest() throws Exception {
        var request = new CreateBankAccountRequest("", new BigDecimal("1000.10"), CurrencyCode.USD);

        mockMvc.perform(post(BANK_ACCOUNTS_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void createBankAccount_withExistingBankAccountName_returnsConflict() throws Exception {
        saveBankAccount();

        // Manual request creation to test if .strip() and ignore case work.
        var request = new CreateBankAccountRequest(" Test ", new BigDecimal("1000.10"), CurrencyCode.USD);

        mockMvc.perform(post(BANK_ACCOUNTS_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void getBankAccount_withExistingBankAccount_returnsOk() throws Exception {
        var bankAccount = saveBankAccount();

        mockMvc.perform(get(getGetBankAccountUri(bankAccount.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bankAccount.getId()))
                .andExpect(jsonPath("$.createdAt").value(bankAccount.getCreatedAt().toString()))
                .andExpect(jsonPath("$.updatedAt").value(bankAccount.getUpdatedAt().toString()))
                .andExpect(jsonPath("$.name").value(bankAccount.getName()))
                .andExpect(jsonPath("$.balance").value(bankAccount.getBalance().doubleValue()))
                .andExpect(jsonPath("$.currency").value(bankAccount.getCurrency().name()));
    }

    @Test
    void getBankAccount_withUnauthenticatedUser_returnsUnauthorized() throws Exception {
        var bankAccount = saveBankAccount();

        mockMvc.perform(get(getGetBankAccountUri(bankAccount.getId())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getBankAccount_withMissingBankAccount_returnsNotFound() throws Exception {
        mockMvc.perform(get(getGetBankAccountUri(999L)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "other.user@email.com")
    void getBankAccount_withBankAccountThatBelongsToAnotherUser_returnsNotFound() throws Exception {
        saveUser("other.user@email.com");
        var bankAccount = saveBankAccount();

        mockMvc.perform(get(getGetBankAccountUri(bankAccount.getId())))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void getAllBankAccounts_withExistingBankAccounts_returnsOk() throws Exception {
        var bankAccount = saveBankAccount();

        mockMvc.perform(get(BANK_ACCOUNTS_URI))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(bankAccount.getId()))
                .andExpect(jsonPath("$[0].createdAt").value(bankAccount.getCreatedAt().toString()))
                .andExpect(jsonPath("$[0].updatedAt").value(bankAccount.getUpdatedAt().toString()))
                .andExpect(jsonPath("$[0].name").value(bankAccount.getName()))
                .andExpect(jsonPath("$[0].balance").value(bankAccount.getBalance().doubleValue()))
                .andExpect(jsonPath("$[0].currency").value(bankAccount.getCurrency().name()));
    }

    @Test
    @WithMockUser(username = "other.user@email.com")
    void getAllBankAccounts_withNoBankAccounts_returnsOkAndEmptyList() throws Exception {
        saveUser("other.user@email.com");
        saveBankAccount();

        mockMvc.perform(get(BANK_ACCOUNTS_URI))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getAllBankAccounts_withUnauthenticatedUser_returnsUnauthorized() throws Exception {
        mockMvc.perform(get(BANK_ACCOUNTS_URI))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void updateBankAccount_withValidRequest_returnsOk() throws Exception {
        var bankAccount = saveBankAccount();
        var request = new UpdateBankAccountRequest("updated");

        mockMvc.perform(put(getGetBankAccountUri(bankAccount.getId()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bankAccount.getId()))
                .andExpect(jsonPath("$.name").value(request.name()));
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void updateBankAccount_withExistingName_returnsConflict() throws Exception {
        var bankAccount = saveBankAccount();
        var user = userRepository.findByEmail("test@email.com").orElseThrow();
        bankAccountRepository.saveAndFlush(
                new BankAccount("existing", new BigDecimal("0.00"), CurrencyCode.EUR, user)
        );
        var request = new UpdateBankAccountRequest(" Existing ");

        mockMvc.perform(put(getGetBankAccountUri(bankAccount.getId()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = "test@email.com")
    void archiveBankAccount_withExistingBankAccount_returnsNoContent() throws Exception {
        var bankAccount = saveBankAccount();

        mockMvc.perform(delete(getGetBankAccountUri(bankAccount.getId()))
                        .with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(getGetBankAccountUri(bankAccount.getId())))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "other.user@email.com")
    void archiveBankAccount_withBankAccountThatBelongsToAnotherUser_returnsNotFound() throws Exception {
        saveUser("other.user@email.com");
        var bankAccount = saveBankAccount();

        mockMvc.perform(delete(getGetBankAccountUri(bankAccount.getId()))
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    private CreateBankAccountRequest buildTestCreateBankAccountRequest() {
        return new CreateBankAccountRequest("test", new BigDecimal("1000.10"), CurrencyCode.USD);
    }

    private void saveUser(String email) {
        var user = new User(email, passwordEncoder.encode("123456789012"), "test", "test");

        userRepository.save(user);
    }

    private BankAccount saveBankAccount() {
        var user = userRepository.findByEmail("test@email.com")
                .orElseThrow(() -> new NotFoundException("User not found"));
        var bankAccount = new BankAccount("test", new BigDecimal("1000.10"), CurrencyCode.USD, user);

        return bankAccountRepository.saveAndFlush(bankAccount);
    }

    private String getGetBankAccountUri(Long id) {
        return BANK_ACCOUNTS_URI + "/" + id;
    }
}
