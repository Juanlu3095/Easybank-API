package com.jcooldevelopment.easybank_api.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.jcooldevelopment.easybank_api.dto.Auth.AuthenticatedUserDto;
import com.jcooldevelopment.easybank_api.dto.Auth.AuthenticatedUserWithJwtDto;

@Component
public class AuthMapper {
    private final ModelMapper modelMapper;

    public AuthMapper(ModelMapper modelMapper){
        this.modelMapper = modelMapper;
    }

    public AuthenticatedUserDto authenticatedUserWithDtoToNoJwt(
        AuthenticatedUserWithJwtDto authenticatedUserWithJwtDto
    ){
        return this.modelMapper.map(authenticatedUserWithJwtDto, AuthenticatedUserDto.class);
    }
}
