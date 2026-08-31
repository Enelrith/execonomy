package com.enelrith.execonomy.user;

import com.enelrith.execonomy.common.exception.AlreadyExistsException;
import com.enelrith.execonomy.user.dto.CreateUserRequest;
import com.enelrith.execonomy.user.dto.UserDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public UserService(PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }
    @Transactional
    public UserDto createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new AlreadyExistsException("Email is already in use");
        }

        String passwordHash = passwordEncoder.encode(request.rawPassword());

        var user = UserMapper.toEntity(request, passwordHash);
        User savedUser;
        try {
            savedUser = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            throw new AlreadyExistsException("Email is already in use");
        }

        log.info("Created user with id: {}", savedUser.getId());

        return UserMapper.toUserDto(savedUser);
    }
}
