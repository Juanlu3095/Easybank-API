package com.jcooldevelopment.easybank_api.service.Auth;

import com.jcooldevelopment.easybank_api.dto.Auth.ChangePasswordDto;
import com.jcooldevelopment.easybank_api.dto.Auth.AuthenticatedUserDto;
import com.jcooldevelopment.easybank_api.dto.Auth.AuthenticatedUserWithJwtDto;
import com.jcooldevelopment.easybank_api.dto.Auth.LoginDto;
import com.jcooldevelopment.easybank_api.dto.Auth.RegisterDto;
import com.jcooldevelopment.easybank_api.dto.Auth.ResetPasswordDto;
import com.jcooldevelopment.easybank_api.exception.IncorrectPasswordException;

import jakarta.servlet.http.Cookie;

public interface AuthService {

    AuthenticatedUserWithJwtDto login (LoginDto request);

    void register (RegisterDto userRegister);

    /**
     * Allows to validate user credentials by jwt and return user's data including role.
     * @param jwt The json web token to validate.
     * @return AuthenticatedUserDto - The user's data.
     * @throws SignatureException If JWT is not valid.
     */
    AuthenticatedUserDto checkCredentials(Cookie jwt);
    
    /**
     * Allows change update password. Credentials are needed. User data is in SecurityContextHolder.
     * @throws IncorrectPasswordException if old password is not correct.
    */
    void changePassword(ChangePasswordDto passwordRequest);

   /**
    * Allows to send an email to update password. Credentials are not needed.
    * @param email The email address where the message will be sent.
    */
    void forgotPassword(String email);

    /**
     * Updates user's password using token obtained by email.
     * @param token The token to find to verify if that user requested wants to reset password using email.
     * @param resetPasswordDto It contains password and repeat password.
     * @return
     */
    void resetPassword(String token, ResetPasswordDto resetPasswordDto);
}
