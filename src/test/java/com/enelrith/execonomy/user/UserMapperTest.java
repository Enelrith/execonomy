package com.enelrith.execonomy.user;

import com.enelrith.execonomy.user.dto.CreateUserRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserMapperTest {

    @Test
    void toEntity_fromCreateUserRequest_returnsUser() {
        var request = new CreateUserRequest(
                " TEST@EMAIL.COM ", "123456789012", " first name ", " last name ");

        var user = UserMapper.toEntity(request, "hashedPassword");

        assertEquals(request.email(), user.getEmail());
        assertEquals("hashedPassword", user.getPasswordHash());
        assertEquals(request.firstName(), user.getFirstName());
        assertEquals(request.lastName(), user.getLastName());
        assertEquals("test@email.com", user.getEmail());
        assertEquals("first name", user.getFirstName());
    }

    @Test
    void toUserDto_fromUser_returnsUserDto() {
        var user = new User("test@email.com", "123456789012", "first name", "last name");

        var userDto = UserMapper.toUserDto(user);

        assertEquals(user.getEmail(), userDto.email());
        assertEquals(user.getFirstName(), userDto.firstName());
        assertEquals(user.getLastName(), userDto.lastName());
    }
}
