package com.example.meteomap.data;

/**
 * Thrown when an API request is attempted without a signed-in user.
 */
public class NotAuthenticatedException extends Exception {

    public NotAuthenticatedException() {
        super("A signed-in user is required to call the Meteo.lt API");
    }
}
