package com.example.meteomap.auth;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.meteomap.R;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

/**
 * Maps Firebase Authentication failures to localizable messages.
 */
public final class AuthErrorMessages {

    private AuthErrorMessages() {
    }

    @StringRes
    public static int forException(@Nullable Exception exception) {
        // The weak password exception extends the invalid credentials one, so it is checked first
        if (exception instanceof FirebaseAuthWeakPasswordException) {
            return R.string.error_auth_weak_password;
        }
        if (exception instanceof FirebaseAuthInvalidCredentialsException
                || exception instanceof FirebaseAuthInvalidUserException) {
            return R.string.error_auth_invalid_credentials;
        }
        if (exception instanceof FirebaseAuthUserCollisionException) {
            return R.string.error_auth_email_in_use;
        }
        if (exception instanceof FirebaseNetworkException) {
            return R.string.error_auth_network;
        }
        if (exception instanceof FirebaseTooManyRequestsException) {
            return R.string.error_auth_too_many_requests;
        }
        return R.string.error_auth_generic;
    }
}
