package com.jcooldevelopment.easybank_api.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jcooldevelopment.easybank_api.contracts.common.Apiresponse;
import com.jcooldevelopment.easybank_api.dto.Auth.AuthenticatedUserDto;
import com.jcooldevelopment.easybank_api.dto.Auth.AuthenticatedUserWithJwtDto;
import com.jcooldevelopment.easybank_api.dto.Auth.ChangePasswordDto;
import com.jcooldevelopment.easybank_api.dto.Auth.ForgotPasswordDto;
import com.jcooldevelopment.easybank_api.dto.Auth.LoginDto;
import com.jcooldevelopment.easybank_api.dto.Auth.RegisterDto;
import com.jcooldevelopment.easybank_api.dto.Auth.ResetPasswordDto;
import com.jcooldevelopment.easybank_api.exception.JwtIsEmptyException;
import com.jcooldevelopment.easybank_api.mapper.AuthMapper;
import com.jcooldevelopment.easybank_api.service.Auth.AuthService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthMapper authMapper;

    public AuthController(AuthService authService, AuthMapper authMapper) {
        this.authService = authService;
        this.authMapper = authMapper;
    }

    @PostMapping("/login")
    public ResponseEntity<Apiresponse<AuthenticatedUserDto>> login(
            @Valid @RequestBody LoginDto userLogin,
            HttpServletResponse response
        ) {
        AuthenticatedUserWithJwtDto userWithJwt = this.authService.login(userLogin);
        AuthenticatedUserDto userData = this.authMapper.authenticatedUserWithDtoToNoJwt(userWithJwt);
        if (userWithJwt.jwt().isBlank()) {
            throw new JwtIsEmptyException("There is a problem with our servers. Please try again later.");
            // return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new Apiresponse<String>("There is a problem in our system. Please contact our support service.", null));
        }
        // Create cookie from Spring Boot
        // https://medium.com/@dasbabai2017/managing-cookies-in-spring-boot-a-practical-guide-with-code-ae7ec37d918f
        Cookie jwtCookie = new Cookie("_easy_tk", userWithJwt.jwt());
        jwtCookie.setHttpOnly(true); // Makes cookie not accesible by Javascript
        jwtCookie.setMaxAge(60*30); // Cookie lifetime 30 minutes
        jwtCookie.setSecure(false); // True if only HTTPS for production
        jwtCookie.setPath("/"); // Cookie send to all endpoints
        response.addCookie(jwtCookie);

        return ResponseEntity.status(HttpStatus.OK)
            .body(new Apiresponse<AuthenticatedUserDto>("Login successful.", userData));
    }

    @PostMapping("/register")
    public ResponseEntity<Apiresponse<Void>> register(@Valid @RequestBody RegisterDto userRegister) {
        this.authService.register(userRegister);
        return ResponseEntity.status(HttpStatus.CREATED).body(new Apiresponse<>("Register successful.", null));
    }

    @GetMapping("/login")
    public ResponseEntity<Apiresponse<AuthenticatedUserDto>> checkLoginStatusAndRole(
        @CookieValue(value = "_easy_tk", required = false) String jwtCookie
        // HttpServletRequest request // Needed if class Cookie is used above
    ){
        if(jwtCookie == null || jwtCookie.isBlank()) {
            throw new BadCredentialsException("User did not provide any credential.");
        }
        // Angular sends cookie with JWT. Retrieve cookie and if not exists throws 401 error
        // https://stackoverflow.com/questions/62071201/filter-array-of-cookies-for-a-specific-cookie-and-get-value-of-a-specific-cookie
        // https://www.baeldung.com/java-servlet-cookies-session
        // This is another way to get cookie. Remember to use jwt.getValue() in checkCredentials from authService:
        /* Cookie jwt = Arrays.stream(request.getCookies())
            .filter(cookie -> "_easy_tk".equals(cookie.getName()))
            .findFirst()
            .orElseThrow(() -> new SignatureException("Credentials not valid."));
        */

        // Spring boot validates it and returns error if user is not, and role if is logged
        AuthenticatedUserDto userData = this.authService.checkCredentials(jwtCookie);
        return ResponseEntity.status(HttpStatus.OK)
            .body(new Apiresponse<AuthenticatedUserDto>("User's credentials validated.", userData));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Apiresponse<Void>> changePassword (@Valid @RequestBody ChangePasswordDto ChangePasswordDto) {
        this.authService.changePassword(ChangePasswordDto);
        return ResponseEntity.status(HttpStatus.OK).body(new Apiresponse<>("Password updated.", null));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Apiresponse<Void>> forgotPassword (@Valid @RequestBody ForgotPasswordDto forgotPasswordDto) {
        this.authService.forgotPassword(forgotPasswordDto.getEmail());
        return ResponseEntity.status(HttpStatus.OK).body(new Apiresponse<>("Email to reset password has been sent.", null));
    }

    @PostMapping("/reset-password/{token}")
    public ResponseEntity<Apiresponse<Void>> resetPassword (
        @Valid @RequestBody ResetPasswordDto resetPasswordDto,
        @PathVariable String token
    ) {
        this.authService.resetPassword(token, resetPasswordDto);
        return ResponseEntity.status(HttpStatus.OK).body(new Apiresponse<>("Password updated.", null));
    }
}
