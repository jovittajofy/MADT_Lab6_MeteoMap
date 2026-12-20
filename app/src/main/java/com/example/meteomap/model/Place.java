package com.example.meteomap.model;

import androidx.annotation.NonNull;

/**
 * A place returned by the Meteo.lt places endpoint.
 */
public final class Place {

    private final String code;
    private final String name;
    private final String administrativeDivision;
    private final double latitude;
    private final double longitude;

    public Place(@NonNull String code, @NonNull String name,
                 @NonNull String administrativeDivision, double latitude, double longitude) {
        this.code = code;
        this.name = name;
        this.administrativeDivision = administrativeDivision;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    @NonNull
    public String getCode() {
        return code;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @NonNull
    public String getAdministrativeDivision() {
        return administrativeDivision;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    @NonNull
    @Override
    public String toString() {
        return name + " (" + administrativeDivision + ")";
    }
}
