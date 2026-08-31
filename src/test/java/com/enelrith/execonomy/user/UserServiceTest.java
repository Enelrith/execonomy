package com.enelrith.execonomy.user;

import com.enelrith.execonomy.common.exception.AlreadyExistsException;
import com.enelrith.execonomy.user.dto.CreateUserRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_withValidRequest_returnsUserDto() {
        var request = buildTestCreateUserRequest();

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.rawPassword())).thenReturn("hashedPassword");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var userDto = userService.createUser(request);

        assertNotNull(userDto);

        verify(userRepository, times(1)).existsByEmail(request.email());
        verify(passwordEncoder, times(1)).encode(request.rawPassword());
        verify(userRepository, times(1)).saveAndFlush(any(User.class));
    }

    @Test
    void createUser_withExistingEmail_throwsAlreadyExistsException() {
        var request = buildTestCreateUserRequest();

        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThrows(AlreadyExistsException.class, () -> userService.createUser(request));

        verify(userRepository, times(1)).existsByEmail(request.email());
    }

    @Test
    void createUser_whenEmailIsInsertedConcurrently_throwsAlreadyExistsException() {
        var request = buildTestCreateUserRequest();

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.rawPassword())).thenReturn("hashedPassword");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate email"));

        assertThrows(AlreadyExistsException.class, () -> userService.createUser(request));
    }

    private CreateUserRequest buildTestCreateUserRequest() {
        return new CreateUserRequest("test@email.com", "123456789012", "first name", "last name");
    }
}
