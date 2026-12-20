package com.example.meteomap.data;

/**
 * Thrown when a Meteo.lt response cannot be parsed.
 */
public class MeteoDataException extends Exception {

    public MeteoDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
