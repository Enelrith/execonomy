package com.enelrith.execonomy.user;

import com.enelrith.execonomy.TestcontainersConfiguration;
import com.enelrith.execonomy.user.dto.CreateUserRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(value = TestcontainersConfiguration.class)
@Transactional
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    private static final String CREATE_USER_URI = "/api/users";

    @Test
    void createUser_withValidRequest_returnsCreatedAndUserDto() throws Exception {
        var request = new CreateUserRequest("test@email.com", "123456789012", "first name", "last name");

        mockMvc.perform(post(CREATE_USER_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value(request.email()))
                .andExpect(jsonPath("$.firstName").value(request.firstName()))
                .andExpect(jsonPath("$.lastName").value(request.lastName()))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void createUser_withInvalidRequest_returnsBadRequest() throws Exception {
        var request = new CreateUserRequest("invalidemail.com", "123456789012", "first name", "last name");

        mockMvc.perform(post(CREATE_USER_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createUser_withExistingEmail_returnsConflict() throws Exception {
        var request1 = new CreateUserRequest("test@email.com", "123456789012", "first first name", "first last name");
        var request2 = new CreateUserRequest(" TEST@EMAIL.COM ", "123456789011", "second first name", "second last name");

        mockMvc.perform(post(CREATE_USER_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post(CREATE_USER_URI)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict());
    }

    @Test
    void createUser_withNoCsrf_returnsForbidden() throws Exception {
        mockMvc.perform(post(CREATE_USER_URI))
                .andExpect(status().isForbidden());
    }
}
