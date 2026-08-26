package com.enelrith.execonomy.user.dto;

import com.enelrith.execonomy.user.RoleName;

public record UserDto(Long id, String email, String firstName, String lastName, RoleName role) {
}