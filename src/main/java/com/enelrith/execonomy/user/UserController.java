package com.enelrith.execonomy.user;

import com.enelrith.execonomy.user.dto.CreateUserRequest;
import com.enelrith.execonomy.user.dto.UserDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody CreateUserRequest request) {
        var userDto = userService.createUser(request);
        var uri = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .pathSegment(userDto.id().toString())
                .build()
                .toUri();
        return ResponseEntity.created(uri).body(userDto);
    }
}
