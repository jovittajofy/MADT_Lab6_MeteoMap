package com.example.meteomap.data;

import androidx.annotation.WorkerThread;

import java.io.IOException;

/**
 * Confirms that the current user is authenticated before the Meteo.lt API is called.
 */
public interface SessionProvider {

    /**
     * Returns normally only when a user is signed in and the session is still valid.
     * Implementations may contact the authentication service, so this blocks and must be
     * called from a background thread.
     *
     * @throws NotAuthenticatedException when nobody is signed in or the session was rejected
     * @throws IOException when the session could not be checked, e.g. without a connection
     */
    @WorkerThread
    void verifySignedInUser() throws NotAuthenticatedException, IOException;
}
