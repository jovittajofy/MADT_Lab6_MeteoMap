package com.example.meteomap.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.example.meteomap.R;
import com.example.meteomap.map.MapActivity;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Sign-in and registration screen backed by Firebase Email/Password authentication.
 * Signed-in users are sent straight to the map.
 */
public class LoginActivity extends AppCompatActivity {

    private final LoginInputValidator validator = new LoginInputValidator();

    private FirebaseAuth firebaseAuth;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private Button signInButton;
    private Button createAccountButton;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        firebaseAuth = FirebaseAuth.getInstance();
        if (firebaseAuth.getCurrentUser() != null) {
            openMap();
            return;
        }

        setContentView(R.layout.activity_login);
        emailLayout = findViewById(R.id.layout_email);
        passwordLayout = findViewById(R.id.layout_password);
        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        signInButton = findViewById(R.id.button_sign_in);
        createAccountButton = findViewById(R.id.button_create_account);
        progressBar = findViewById(R.id.progress_login);

        signInButton.setOnClickListener(view -> submit(false));
        createAccountButton.setOnClickListener(view -> submit(true));
    }

    private void submit(boolean createAccount) {
        String email = textOf(emailInput).trim();
        String password = textOf(passwordInput);

        boolean emailValid = showValidation(emailLayout, validator.validateEmail(email));
        boolean passwordValid = showValidation(passwordLayout, validator.validatePassword(password));
        if (!emailValid || !passwordValid) {
            return;
        }

        setBusy(true);
        Task<AuthResult> task = createAccount
                ? firebaseAuth.createUserWithEmailAndPassword(email, password)
                : firebaseAuth.signInWithEmailAndPassword(email, password);
        task.addOnCompleteListener(this, result -> {
            setBusy(false);
            if (result.isSuccessful()) {
                openMap();
            } else {
                showError(AuthErrorMessages.forException(result.getException()));
            }
        });
    }

    /**
     * Shows the validation message on the field and returns whether the value is valid.
     */
    private boolean showValidation(@NonNull TextInputLayout layout,
                                   @NonNull LoginInputValidator.Result result) {
        @StringRes int message = messageFor(result);
        layout.setError(message == 0
                ? null
                : getString(message, LoginInputValidator.MIN_PASSWORD_LENGTH));
        return result == LoginInputValidator.Result.VALID;
    }

    @StringRes
    private static int messageFor(@NonNull LoginInputValidator.Result result) {
        switch (result) {
            case EMAIL_EMPTY:
                return R.string.error_email_empty;
            case EMAIL_INVALID:
                return R.string.error_email_invalid;
            case PASSWORD_EMPTY:
                return R.string.error_password_empty;
            case PASSWORD_TOO_SHORT:
                return R.string.error_password_too_short;
            case VALID:
            default:
                return 0;
        }
    }

    private void setBusy(boolean busy) {
        progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
        signInButton.setEnabled(!busy);
        createAccountButton.setEnabled(!busy);
        emailInput.setEnabled(!busy);
        passwordInput.setEnabled(!busy);
    }

    private void showError(@StringRes int message) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
    }

    private void openMap() {
        startActivity(new Intent(this, MapActivity.class));
        finish();
    }

    @NonNull
    private static String textOf(@NonNull TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }
}
