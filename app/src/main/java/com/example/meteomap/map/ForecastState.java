package com.example.meteomap.map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.meteomap.model.ForecastEntry;
import com.example.meteomap.model.Place;

/**
 * State of the forecast shown for the selected place.
 */
public final class ForecastState {

    public enum Status {
        LOADING,
        LOADED,
        ERROR
    }

    private final Place place;
    private final Status status;
    @Nullable
    private final ForecastEntry entry;
    @StringRes
    private final int errorMessage;

    private ForecastState(@NonNull Place place, @NonNull Status status,
                          @Nullable ForecastEntry entry, @StringRes int errorMessage) {
        this.place = place;
        this.status = status;
        this.entry = entry;
        this.errorMessage = errorMessage;
    }

    @NonNull
    static ForecastState loading(@NonNull Place place) {
        return new ForecastState(place, Status.LOADING, null, 0);
    }

    @NonNull
    static ForecastState loaded(@NonNull Place place, @NonNull ForecastEntry entry) {
        return new ForecastState(place, Status.LOADED, entry, 0);
    }

    @NonNull
    static ForecastState error(@NonNull Place place, @StringRes int errorMessage) {
        return new ForecastState(place, Status.ERROR, null, errorMessage);
    }

    @NonNull
    public Place getPlace() {
        return place;
    }

    @NonNull
    public Status getStatus() {
        return status;
    }

    @Nullable
    public ForecastEntry getEntry() {
        return entry;
    }

    @StringRes
    public int getErrorMessage() {
        return errorMessage;
    }
}
