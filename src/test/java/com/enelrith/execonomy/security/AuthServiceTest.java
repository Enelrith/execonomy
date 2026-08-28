package com.enelrith.execonomy.security;

import com.enelrith.execonomy.common.exception.NotFoundException;
import com.enelrith.execonomy.user.User;
import com.enelrith.execonomy.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    void me_withExistingEmail_returnsUserDto() {
        var user = buildTestUser();

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        var userDto = authService.me(user.getEmail());

        assertNotNull(userDto);

        verify(userRepository).findByEmail(user.getEmail());
    }

    @Test
    void me_withNonExistingEmail_returnsNotFoundException() {
        var user = buildTestUser();

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());

        var userEmail = user.getEmail();
        assertThrows(NotFoundException.class, () -> authService.me(userEmail));
    }

    private User buildTestUser() {
        return new User("test@email.com", "passwordHash", "test", "test");
    }
}
