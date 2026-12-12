package com.jcooldevelopment.easybank_api.validator;

import java.util.regex.Pattern;

import com.jcooldevelopment.easybank_api.annotations.PhoneAnnotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneValidator implements ConstraintValidator<PhoneAnnotation, String>{

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // '/' in Java is not necessary to delimitir a regex like in Javascript
        Pattern pattern = Pattern.compile("^[+][0-9]+$");

        return pattern.matcher(value).matches();
    }

}
