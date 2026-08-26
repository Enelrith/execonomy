package com.enelrith.execonomy.security;

import com.enelrith.execonomy.common.exception.NotFoundException;
import com.enelrith.execonomy.user.UserMapper;
import com.enelrith.execonomy.user.UserRepository;
import com.enelrith.execonomy.user.dto.UserDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserDto me(String email) {
        var user = userRepository.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found"));

        return UserMapper.toUserDto(user);
    }
}
