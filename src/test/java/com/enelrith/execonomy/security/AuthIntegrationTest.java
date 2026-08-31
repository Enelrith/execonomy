package com.enelrith.execonomy.security;

import com.enelrith.execonomy.TestcontainersConfiguration;
import com.enelrith.execonomy.user.User;
import com.enelrith.execonomy.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(value = TestcontainersConfiguration.class)
@Transactional
class AuthIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String LOGIN_URI = "/api/auth/login";
    private static final String ME_URI = "/api/auth/me";
    private static final String LOGOUT_URI = "/api/auth/logout";

    @BeforeEach
    void setup() {
        var user = new User("test@email.com", passwordEncoder.encode("123456789012"), "test", "test");

        userRepository.save(user);
    }

    @Test
    void login_withValidCredentials_returnsNoContent() throws Exception {
        var credentials = buildValidCredentials();

        mockMvc.perform(post(LOGIN_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .formField("email", credentials.get("email"))
                        .formField("password", credentials.get("password")))
                .andExpect(status().isNoContent())
                .andExpect(authenticated());
    }

    @Test
    void login_withEmailCaseAndWhitespaceDifferences_returnsNoContent() throws Exception {
        mockMvc.perform(post(LOGIN_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .formField("email", " TEST@EMAIL.COM ")
                        .formField("password", "123456789012"))
                .andExpect(status().isNoContent())
                .andExpect(authenticated().withUsername("test@email.com"));
    }

    @Test
    void login_withInvalidCredentials_returnsUnauthorized() throws Exception {
        var email = "invalid@email.com";
        var password = "123456789012";

        mockMvc.perform(post(LOGIN_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .formField("email", email)
                        .formField("password", password))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_withNoCsrf_returnsForbidden() throws Exception {
        mockMvc.perform(post(LOGIN_URI))
                .andExpect(status().isForbidden());
    }

    @Test
    void me_withAuthenticatedUser_returnsOkAndUserDto() throws Exception {
        var credentials = buildValidCredentials();

        var result = mockMvc.perform(post(LOGIN_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .formField("email", credentials.get("email"))
                        .formField("password", credentials.get("password")))
                .andExpect(status().isNoContent())
                .andExpect(authenticated())
                .andReturn();

        var session = (MockHttpSession) result.getRequest().getSession();

        assertNotNull(session);

        mockMvc.perform(get(ME_URI)
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value(credentials.get("email")))
                .andExpect(jsonPath("$.firstName").value("test"))
                .andExpect(jsonPath("$.lastName").value("test"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void me_withUnauthenticatedUser_returnsUnauthorized() throws Exception {
        mockMvc.perform(get(ME_URI))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_returnsNoContentAndDeletesCookies() throws Exception {
        var credentials = buildValidCredentials();

        var resultLogin = mockMvc.perform(post(LOGIN_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .formField("email", credentials.get("email"))
                        .formField("password", credentials.get("password")))
                .andExpect(status().isNoContent())
                .andExpect(authenticated())
                .andReturn();

        var sessionLogin = (MockHttpSession) resultLogin.getRequest().getSession(false);

        assertNotNull(sessionLogin);

        var resultLogout = mockMvc.perform(post(LOGOUT_URI)
                        .with(csrf())
                        .session(sessionLogin))
                .andExpect(status().isNoContent())
                .andExpect(unauthenticated())
                .andExpect(cookie().maxAge("JSESSIONID", 0))
                .andExpect(cookie().maxAge("XSRF-TOKEN", 0))
                .andReturn();

        var sessionLogout = (MockHttpSession) resultLogout.getRequest().getSession(false);

        assertNull(sessionLogout);
    }

    private Map<String, String> buildValidCredentials() {
        Map<String, String> credentials = new HashMap<>();

        credentials.put("email", "test@email.com");
        credentials.put("password", "123456789012");

        return credentials;
    }
}
