package com.example.meteomap.map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.meteomap.model.ForecastEntry;

import java.util.List;

/**
 * Picks the forecast timestamp that describes the current hour.
 */
public final class ForecastSelector {

    private ForecastSelector() {
    }

    /**
     * Returns the latest entry that starts at or before {@code nowUtcMillis}; when every
     * entry is in the future the earliest one is returned. Returns null for an empty list.
     */
    @Nullable
    public static ForecastEntry selectCurrent(@NonNull List<ForecastEntry> entries,
                                              long nowUtcMillis) {
        ForecastEntry current = null;
        ForecastEntry earliest = null;
        for (ForecastEntry entry : entries) {
            long time = entry.getForecastTimeUtcMillis();
            if (earliest == null || time < earliest.getForecastTimeUtcMillis()) {
                earliest = entry;
            }
            if (time <= nowUtcMillis
                    && (current == null || time > current.getForecastTimeUtcMillis())) {
                current = entry;
            }
        }
        return current != null ? current : earliest;
    }
}
