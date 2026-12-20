package com.example.meteomap.map;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.meteomap.R;

/**
 * Maps Meteo.lt condition codes to localizable descriptions.
 */
public final class WeatherConditions {

    private WeatherConditions() {
    }

    @StringRes
    public static int descriptionFor(@Nullable String conditionCode) {
        if (conditionCode == null) {
            return R.string.condition_unknown;
        }
        switch (conditionCode) {
            case "clear":
                return R.string.condition_clear;
            case "partly-cloudy":
                return R.string.condition_partly_cloudy;
            case "cloudy-with-sunny-intervals":
                return R.string.condition_cloudy_with_sunny_intervals;
            case "cloudy":
                return R.string.condition_cloudy;
            case "light-rain":
                return R.string.condition_light_rain;
            case "rain":
                return R.string.condition_rain;
            case "heavy-rain":
                return R.string.condition_heavy_rain;
            case "thunder":
                return R.string.condition_thunder;
            case "isolated-thunderstorms":
                return R.string.condition_isolated_thunderstorms;
            case "thunderstorms":
                return R.string.condition_thunderstorms;
            case "heavy-rain-with-thunderstorms":
                return R.string.condition_heavy_rain_with_thunderstorms;
            case "light-sleet":
                return R.string.condition_light_sleet;
            case "sleet":
                return R.string.condition_sleet;
            case "freezing-rain":
                return R.string.condition_freezing_rain;
            case "hail":
                return R.string.condition_hail;
            case "light-snow":
                return R.string.condition_light_snow;
            case "snow":
                return R.string.condition_snow;
            case "heavy-snow":
                return R.string.condition_heavy_snow;
            case "fog":
                return R.string.condition_fog;
            default:
                return R.string.condition_unknown;
        }
    }
}
