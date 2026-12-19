package com.jcooldevelopment.easybank_api.dto.Auth;

import com.jcooldevelopment.easybank_api.contracts.enums.UserRole;

// https://www.arquitecturajava.com/java-record-class-y-jdk-14/
/**
* Record used to save info about the user who did login successfully and the JWT.
*/
public record AuthenticatedUserWithJwtDto(
    String name,
    String surname,
    String email,
    String phone,
    UserRole role,
    boolean isAccountLocked,
    boolean isEnabled,
    String jwt
) {
    
}
