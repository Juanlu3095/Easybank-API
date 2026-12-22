package com.jcooldevelopment.easybank_api.dto.Auth;

import com.jcooldevelopment.easybank_api.contracts.enums.UserRole;

/**
 * This is the DTO we need to send to frontend
 * AuthenticatedUserDto
 */
public record AuthenticatedUserDto(
    String name,
    String surname,
    String email,
    String phone,
    UserRole role,
    boolean isAccountLocked,
    boolean isEnabled
) {
} 
