package com.example.meteomap.auth;

import androidx.annotation.NonNull;
import androidx.annotation.WorkerThread;

import com.example.meteomap.data.NotAuthenticatedException;
import com.example.meteomap.data.SessionProvider;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;

import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * {@link SessionProvider} backed by Firebase Authentication. Besides checking that a user is
 * signed in, it asks Firebase for the user's ID token: a valid cached token is returned at once,
 * an expired one is refreshed with Firebase, and the refresh fails for accounts that were
 * disabled or deleted or whose session was revoked.
 */
public final class FirebaseSessionProvider implements SessionProvider {

    private static final long TOKEN_TIMEOUT_SECONDS = 15;

    private final FirebaseAuth firebaseAuth;

    public FirebaseSessionProvider(@NonNull FirebaseAuth firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }

    @WorkerThread
    @Override
    public void verifySignedInUser() throws NotAuthenticatedException, IOException {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            throw new NotAuthenticatedException();
        }
        try {
            Tasks.await(user.getIdToken(false), TOKEN_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof FirebaseAuthException) {
                // Firebase rejected the session: treat the user as signed out
                firebaseAuth.signOut();
                throw new NotAuthenticatedException();
            }
            throw new IOException("Could not verify the Firebase session", cause);
        } catch (TimeoutException e) {
            throw new IOException("Timed out while verifying the Firebase session", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while verifying the Firebase session", e);
        }
    }
}
