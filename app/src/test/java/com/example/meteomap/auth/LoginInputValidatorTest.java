package com.example.meteomap.auth;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class LoginInputValidatorTest {

    private final LoginInputValidator validator = new LoginInputValidator();

    @Test
    public void validateEmail() {
        assertEquals(LoginInputValidator.Result.EMAIL_EMPTY, validator.validateEmail(null));
        assertEquals(LoginInputValidator.Result.EMAIL_EMPTY, validator.validateEmail("  "));
        assertEquals(LoginInputValidator.Result.EMAIL_INVALID, validator.validateEmail("user"));
        assertEquals(LoginInputValidator.Result.EMAIL_INVALID,
                validator.validateEmail("user@host"));
        assertEquals(LoginInputValidator.Result.VALID,
                validator.validateEmail(" student@example.com "));
    }

    @Test
    public void validatePassword() {
        assertEquals(LoginInputValidator.Result.PASSWORD_EMPTY, validator.validatePassword(""));
        assertEquals(LoginInputValidator.Result.PASSWORD_TOO_SHORT,
                validator.validatePassword("12345"));
        assertEquals(LoginInputValidator.Result.VALID, validator.validatePassword("123456"));
    }
}
