package com.jcooldevelopment.easybank_api.dto.Auth;

import com.jcooldevelopment.easybank_api.contracts.enums.UserRole;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * This is the DTO we need to send to frontend
 * AuthenticatedUserDto
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticatedUserDto {
    String name;
    String surname;
    String email;
    String phone;
    UserRole role;
    boolean isAccountLocked;
    boolean isEnabled;
}
