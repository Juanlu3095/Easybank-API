package com.jcooldevelopment.easybank_api.config;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.HashMap;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.jcooldevelopment.easybank_api.contracts.common.CustomProblemDetail;
import com.jcooldevelopment.easybank_api.exception.AccountNotActivatedException;
import com.jcooldevelopment.easybank_api.exception.AccountPurposeNotValid;
import com.jcooldevelopment.easybank_api.exception.ActivationCodeExpiredException;
import com.jcooldevelopment.easybank_api.exception.ClientPinAlreadySetException;
import com.jcooldevelopment.easybank_api.exception.ClientPinIncorrectException;
import com.jcooldevelopment.easybank_api.exception.ClientPinNotSetException;
import com.jcooldevelopment.easybank_api.exception.ResourceAlreadyExists;
import com.jcooldevelopment.easybank_api.exception.DniAlreadyExistsException;
import com.jcooldevelopment.easybank_api.exception.EmailAlreadyExistsException;
import com.jcooldevelopment.easybank_api.exception.EmailCouldNotBeSendException;
import com.jcooldevelopment.easybank_api.exception.EncryptionException;
import com.jcooldevelopment.easybank_api.exception.IncorrectPasswordException;
import com.jcooldevelopment.easybank_api.exception.JwtIsEmptyException;
import com.jcooldevelopment.easybank_api.exception.NotEnoughBalanceException;
import com.jcooldevelopment.easybank_api.exception.OperationAuthorizationExpiredException;
import com.jcooldevelopment.easybank_api.exception.OrdererAndBeneficiaryCannotBeSameException;
import com.jcooldevelopment.easybank_api.exception.ResetPasswordExpiredException;
import com.jcooldevelopment.easybank_api.exception.ResourceNotFoundException;
import com.jcooldevelopment.easybank_api.exception.UserAlreadyEnabledException;
import com.jcooldevelopment.easybank_api.exception.UserNotAuthorizedException;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalErrorHandler {

    // 401 Exception. AuthenticationException is for every exception even blocked and not enabled, BadCredentials is not.
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleAuthenticationException (BadCredentialsException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/401"));
        problemDetails.setTitle("Credentials not valid");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problemDetails);
    }

    // JWT Exceptions for 401 errors. Modified or secrets or algorythm are not equals.
    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<ProblemDetail> handleSignatureException (SignatureException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
            "Credentials not valid.");
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/401"));
        problemDetails.setTitle("Credentials not valid");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problemDetails);
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ProblemDetail> handleExpiredJwtException (ExpiredJwtException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
            "Credentials expired.");
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/401"));
        problemDetails.setTitle("Expired credentials");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problemDetails);
    }

    // Incorrect old password when trying to update password
    @ExceptionHandler(IncorrectPasswordException.class)
    public ResponseEntity<ProblemDetail> handlePasswordNotValidException (IncorrectPasswordException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/401"));
        problemDetails.setTitle("Credentials not valid");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problemDetails);
    }

    // Pin not established yet. Error 401
    @ExceptionHandler(ClientPinNotSetException.class)
    public ResponseEntity<ProblemDetail> handleClientPinNotSetException (ClientPinNotSetException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/401"));
        problemDetails.setTitle("Client PIN not set");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problemDetails);
    }

    // Incorrect PIN to authorize an operation
    @ExceptionHandler(ClientPinIncorrectException.class)
    public ResponseEntity<ProblemDetail> handleClientPinIncorrectException (ClientPinIncorrectException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/401"));
        problemDetails.setTitle("Incorrect PIN");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problemDetails);
    }

    // 403 exception when user is not authorized for certain resources
    @ExceptionHandler(UserNotAuthorizedException.class)
    public ResponseEntity<ProblemDetail> handleUserNotAuthorizedException (UserNotAuthorizedException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/403"));
        problemDetails.setTitle("User not authorized");

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problemDetails);
    }

    // 403 error when user is locked/blocked
    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ProblemDetail> handleLockedException (LockedException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/403"));
        problemDetails.setTitle("User blocked");

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problemDetails);
    }

    // 403 error when user is not enabled
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ProblemDetail> handleDisabledException (DisabledException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/403"));
        problemDetails.setTitle("User disabled");

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problemDetails);
    }

    // 404 exception
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleResourceNotFoundException (ResourceNotFoundException exception) {
        // ProblemDetail follows RFC for showing errors
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/404"));
        problemDetails.setTitle("Resource not found");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problemDetails);
    }

    // 409 exception for email
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleEmailAlreadyExistsException (EmailAlreadyExistsException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/409"));
        problemDetails.setTitle("Email already exists");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetails);
    }

    // 409 exception for DNI
    @ExceptionHandler(DniAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleDniAlreadyExistsException (DniAlreadyExistsException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/409"));
        problemDetails.setTitle("DNI already exists");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetails);
    }

    // 409 exception when country already exists
    @ExceptionHandler(ResourceAlreadyExists.class)
    public ResponseEntity<ProblemDetail> handleCountryAlreadyExists (ResourceAlreadyExists exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/409"));
        problemDetails.setTitle("Resource already exists");
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetails);
    }

    // 409 exception when account balance is not enough for an operation
    @ExceptionHandler(NotEnoughBalanceException.class)
    public ResponseEntity<ProblemDetail> handleNotEnoughBalance (NotEnoughBalanceException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/409"));
        problemDetails.setTitle("The account's balance is not enough for this operation");
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetails);
    }

    // 409 exception when bank account is not activated
    @ExceptionHandler(AccountNotActivatedException.class)
    public ResponseEntity<ProblemDetail> handleAccountNotActivated (AccountNotActivatedException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/409"));
        problemDetails.setTitle("Account not activated");
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetails);
    }

    // 409 exception when orderer and beneficiary accounts are the same for creating an operation
    @ExceptionHandler(OrdererAndBeneficiaryCannotBeSameException.class)
    public ResponseEntity<ProblemDetail> handleOrdererAndBeneficiaryCannotBeSame (OrdererAndBeneficiaryCannotBeSameException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/409"));
        problemDetails.setTitle("Orderer and beneficiary cannot be the same");
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetails);
    }

    // 409 exception when using client account for internal purposes
    @ExceptionHandler(AccountPurposeNotValid.class)
    public ResponseEntity<ProblemDetail> handleAccountPurposeNotValid (AccountPurposeNotValid exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/409"));
        problemDetails.setTitle("Account not valid for this purpose");
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetails);
    }

    // 409 exception when user's pin already exists and client wants to set another
    @ExceptionHandler(ClientPinAlreadySetException.class)
    public ResponseEntity<ProblemDetail> handleClientPinAlreadySetException (ClientPinAlreadySetException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/409"));
        problemDetails.setTitle("User's pin already set");
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetails);
    }

    // Exception for an expired activation code. Code error 410
    @ExceptionHandler(ActivationCodeExpiredException.class)
    public ResponseEntity<ProblemDetail> handleActivationCodeExpiredException (ActivationCodeExpiredException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.GONE,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/410"));
        problemDetails.setTitle("Activation code expired");

        return ResponseEntity.status(HttpStatus.GONE).body(problemDetails);
    }

    // 410 exception for Expired Reset Password token
    @ExceptionHandler(ResetPasswordExpiredException.class)
    public ResponseEntity<ProblemDetail> handleResetPasswordExpiredException (ResetPasswordExpiredException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.GONE,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/410"));
        problemDetails.setTitle("Expired token");

        return ResponseEntity.status(HttpStatus.GONE).body(problemDetails);
    }

    // 410 exception for expired operation authorization
    @ExceptionHandler(OperationAuthorizationExpiredException.class)
    public ResponseEntity<ProblemDetail> handleOperationAuthorizationExpiredException (OperationAuthorizationExpiredException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.GONE,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/410"));
        problemDetails.setTitle("Operation authorization expired");

        return ResponseEntity.status(HttpStatus.GONE).body(problemDetails);
    }

    // Exception for an already enabled user. Code error 410
    @ExceptionHandler(UserAlreadyEnabledException.class)
    public ResponseEntity<ProblemDetail> handleUserAlreadyEnabled (UserAlreadyEnabledException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.GONE,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/410"));
        problemDetails.setTitle("Account already enabled");

        return ResponseEntity.status(HttpStatus.GONE).body(problemDetails);
    }

    // 422 exception with MethodArgumentNotValidException interception
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValidException (MethodArgumentNotValidException exception) {

        // Unordered list with key (name of field with error) and value (message of error)
        // https://stackoverflow.com/questions/79301881/spring-problem-detail-response-how-to-add-custom-fields
        HashMap<String, String> errors = new HashMap<>();
        for (FieldError fieldError: exception.getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        // https://howtodoinjava.com/spring-mvc/spring-problemdetail-errorresponse/
        CustomProblemDetail problemDetails = new CustomProblemDetail();
        problemDetails.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        problemDetails.setDetail("One or more fields have wrong format.");
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/422"));
        problemDetails.setTitle("Request body not valid");
        problemDetails.setTimestamp(LocalDateTime.now());
        problemDetails.setErrors("errors", errors);

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(problemDetails);
    }

    // Exception for RequestParams in controllers, which is a 422 error
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraintViolationException (ConstraintViolationException exception) {
        HashMap<String, String> errors = new HashMap<>();
        for (ConstraintViolation<?> error: exception.getConstraintViolations()) {
            errors.put(exception.getConstraintViolations().iterator().next().getPropertyPath().toString().split("\\.")[1],
              error.getMessage()
            );
        }
        CustomProblemDetail problemDetails = new CustomProblemDetail();
        problemDetails.setStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        problemDetails.setDetail("One or more params are wrong.");
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/422"));
        problemDetails.setTitle("Params not valid"); // It can be request params (?id=0) or path variable
        problemDetails.setTimestamp(LocalDateTime.now());
        problemDetails.setProperty("errors", errors);

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(problemDetails);
    }

    // Exception for pathVariables in Controllers, error 422
    // https://www.codejava.net/frameworks/spring-boot/rest-api-validate-path-variables-examples
    // https://stacktips.com/articles/how-to-validate-the-pathvariable-in-spring-boot
    // Explanation about exception class: https://blog.masteringbackend.com/mastering-path-variable-in-spring-boot
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleRequestPathVariableMismatchException(MethodArgumentTypeMismatchException exception){
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT,
            "Path variable has no correct format.");
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/422"));
        problemDetails.setTitle("Invalid path variable");
    
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(problemDetails);
    }

    // 500 exception
    /* @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleException (Exception exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
            "This service is not available right now. Please try later.");
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/500"));
        problemDetails.setTitle("Service unavailable");

        // See for logs in production: https://www.baeldung.com/spring-boot-logging

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problemDetails);
    } */

    // Message Exception for Login when JWT is empty
    @ExceptionHandler(JwtIsEmptyException.class)
    public ResponseEntity<ProblemDetail> handleJwtIsEmptyException (JwtIsEmptyException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/500"));
        problemDetails.setTitle("Login could not be executed");

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(problemDetails);
    }

    // Message exception for crypto errors
    @ExceptionHandler(EncryptionException.class)
    public ResponseEntity<ProblemDetail> handleEncryptionException (EncryptionException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/500"));
        problemDetails.setTitle("Service unavailable.");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problemDetails);
    }

    // Message Exception from jakarta.mail
    @ExceptionHandler(EmailCouldNotBeSendException.class)
    public ResponseEntity<ProblemDetail> handleMessagingException (EmailCouldNotBeSendException exception) {
        ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
            exception.getMessage());
        problemDetails.setType(URI.create("https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/502"));
        problemDetails.setTitle("Message could not be send.");

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(problemDetails);
    }
}
