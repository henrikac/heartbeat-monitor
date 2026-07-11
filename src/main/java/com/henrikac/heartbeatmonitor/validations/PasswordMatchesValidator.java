package com.henrikac.heartbeatmonitor.validations;

import com.henrikac.heartbeatmonitor.dtos.SignupForm;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, Object> {
    @Override
    public void initialize(PasswordMatches constraintAnnotation) { }

    @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context) {
        SignupForm userCreateDto = (SignupForm) obj;

        if (userCreateDto.password() == null || userCreateDto.confirmPassword() == null) {
            return true;
        }

        return userCreateDto.password().equals(userCreateDto.confirmPassword());
    }
}
