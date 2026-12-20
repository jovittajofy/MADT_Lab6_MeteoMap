package com.example.meteomap.model;

import androidx.annotation.Nullable;

/**
 * One hourly forecast timestamp from the Meteo.lt long-term forecast endpoint.
 * Optional numeric values that are missing in the response are stored as {@link Double#NaN}.
 */
public final class ForecastEntry {

    private final long forecastTimeUtcMillis;
    private final double airTemperature;
    private final double feelsLikeTemperature;
    private final double windSpeed;
    private final double windGust;
    private final double relativeHumidity;
    private final double totalPrecipitation;
    @Nullable
    private final String conditionCode;

    public ForecastEntry(long forecastTimeUtcMillis, double airTemperature,
                         double feelsLikeTemperature, double windSpeed, double windGust,
                         double relativeHumidity, double totalPrecipitation,
                         @Nullable String conditionCode) {
        this.forecastTimeUtcMillis = forecastTimeUtcMillis;
        this.airTemperature = airTemperature;
        this.feelsLikeTemperature = feelsLikeTemperature;
        this.windSpeed = windSpeed;
        this.windGust = windGust;
        this.relativeHumidity = relativeHumidity;
        this.totalPrecipitation = totalPrecipitation;
        this.conditionCode = conditionCode;
    }

    public long getForecastTimeUtcMillis() {
        return forecastTimeUtcMillis;
    }

    public double getAirTemperature() {
        return airTemperature;
    }

    public double getFeelsLikeTemperature() {
        return feelsLikeTemperature;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public double getWindGust() {
        return windGust;
    }

    public double getRelativeHumidity() {
        return relativeHumidity;
    }

    public double getTotalPrecipitation() {
        return totalPrecipitation;
    }

    @Nullable
    public String getConditionCode() {
        return conditionCode;
    }
}
