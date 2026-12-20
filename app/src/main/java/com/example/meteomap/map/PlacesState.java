package com.example.meteomap.map;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

/**
 * State of the download of all places.
 */
public final class PlacesState {

    public enum Status {
        LOADING,
        LOADED,
        ERROR,
        NOT_AUTHENTICATED
    }

    private final Status status;
    @StringRes
    private final int errorMessage;

    private PlacesState(@NonNull Status status, @StringRes int errorMessage) {
        this.status = status;
        this.errorMessage = errorMessage;
    }

    @NonNull
    static PlacesState loading() {
        return new PlacesState(Status.LOADING, 0);
    }

    @NonNull
    static PlacesState loaded() {
        return new PlacesState(Status.LOADED, 0);
    }

    @NonNull
    static PlacesState error(@StringRes int errorMessage) {
        return new PlacesState(Status.ERROR, errorMessage);
    }

    @NonNull
    static PlacesState notAuthenticated() {
        return new PlacesState(Status.NOT_AUTHENTICATED, 0);
    }

    @NonNull
    public Status getStatus() {
        return status;
    }

    @StringRes
    public int getErrorMessage() {
        return errorMessage;
    }
}
