package com.jcooldevelopment.easybank_api.mapper;

import org.springframework.stereotype.Component;

import com.jcooldevelopment.easybank_api.dto.Auth.AuthenticatedUserDto;
import com.jcooldevelopment.easybank_api.dto.Auth.AuthenticatedUserWithJwtDto;

@Component
public class AuthMapper {
    // Record with Model Mapper: https://stackoverflow.com/questions/62455515/how-can-i-use-java-records-as-dto-with-modelmapper
    // https://asjordi.dev/blog/setters-en-un-record-en-java/ How to create a record with another
    public AuthenticatedUserDto authenticatedUserWithDtoToNoJwt(
        AuthenticatedUserWithJwtDto authenticatedUserWithJwtDto
    ){
        return new AuthenticatedUserDto(
            authenticatedUserWithJwtDto.name(),
            authenticatedUserWithJwtDto.surname(),
            authenticatedUserWithJwtDto.email(),
            authenticatedUserWithJwtDto.phone(),
            authenticatedUserWithJwtDto.role(),
            authenticatedUserWithJwtDto.isAccountLocked(),
            authenticatedUserWithJwtDto.isEnabled()
        );
    }
}
