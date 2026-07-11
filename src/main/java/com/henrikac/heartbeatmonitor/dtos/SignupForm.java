package com.henrikac.heartbeatmonitor.dtos;

import com.henrikac.heartbeatmonitor.validations.PasswordMatches;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.Length;

@PasswordMatches
public record SignupForm(
        @NotEmpty
        @Email
        String email,
        @NotEmpty
        @Length(min = 6, message = "Password must be at least 6 characters")
        String password,
        @NotEmpty
        String confirmPassword
) {
}
