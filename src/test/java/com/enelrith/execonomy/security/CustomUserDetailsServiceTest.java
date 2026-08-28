package com.enelrith.execonomy.security;

import com.enelrith.execonomy.user.User;
import com.enelrith.execonomy.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void loadUserByUsername_withExistingEmail_returnsUserDetails() {
        var user = buildTestUser();

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        var userDetails = customUserDetailsService.loadUserByUsername(user.getEmail());

        assertEquals(user.getEmail(), userDetails.getUsername());
        assertEquals(user.getPasswordHash(), userDetails.getPassword());
        assertEquals(1, userDetails.getAuthorities().size());
        assertEquals(
                "ROLE_USER",
                userDetails.getAuthorities().stream().findFirst().isPresent()
                        ? userDetails.getAuthorities().stream().findFirst().get().getAuthority()
                        : null
        );
        assertTrue(userDetails.isEnabled());

        verify(userRepository, times((1))).findByEmail(user.getEmail());
    }

    @Test
    void loadUserByUsername_withNonExistingEmail_returnsUsernameNotFoundException() {
        var user = buildTestUser();

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());

        var userEmail = user.getEmail();
        assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername(userEmail)
        );
    }

    private User buildTestUser() {
        return new User("test@email.com", "passwordHash", "test", "test");
    }
}
