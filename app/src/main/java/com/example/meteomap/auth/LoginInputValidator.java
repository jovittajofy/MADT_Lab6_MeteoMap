package com.example.meteomap.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.regex.Pattern;

/**
 * Validates the email and password entered on the login screen before they are sent to Firebase.
 */
public final class LoginInputValidator {

    /** Firebase Authentication rejects passwords shorter than six characters. */
    public static final int MIN_PASSWORD_LENGTH = 6;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    /**
     * Result of validating login input.
     */
    public enum Result {
        VALID,
        EMAIL_EMPTY,
        EMAIL_INVALID,
        PASSWORD_EMPTY,
        PASSWORD_TOO_SHORT
    }

    @NonNull
    public Result validateEmail(@Nullable String email) {
        String trimmed = email == null ? "" : email.trim();
        if (trimmed.isEmpty()) {
            return Result.EMAIL_EMPTY;
        }
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            return Result.EMAIL_INVALID;
        }
        return Result.VALID;
    }

    @NonNull
    public Result validatePassword(@Nullable String password) {
        if (password == null || password.isEmpty()) {
            return Result.PASSWORD_EMPTY;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return Result.PASSWORD_TOO_SHORT;
        }
        return Result.VALID;
    }
}
