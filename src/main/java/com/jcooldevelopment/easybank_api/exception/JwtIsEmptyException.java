package com.jcooldevelopment.easybank_api.exception;

public class JwtIsEmptyException extends RuntimeException{
    public JwtIsEmptyException(String message){
        super(message);
    }
}
