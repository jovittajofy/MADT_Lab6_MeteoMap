package com.example.meteomap.map;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.meteomap.R;
import com.example.meteomap.model.ForecastEntry;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Builds the localized text shown in the place details panel.
 */
final class ForecastFormatter {

    private final Context context;

    ForecastFormatter(@NonNull Context context) {
        this.context = context;
    }

    @NonNull
    String format(@NonNull ForecastEntry entry) {
        List<String> lines = new ArrayList<>();
        DateFormat timeFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
        lines.add(context.getString(R.string.forecast_time,
                timeFormat.format(new Date(entry.getForecastTimeUtcMillis()))));
        lines.add(context.getString(WeatherConditions.descriptionFor(entry.getConditionCode())));
        if (Double.isNaN(entry.getFeelsLikeTemperature())) {
            lines.add(context.getString(R.string.forecast_temperature, entry.getAirTemperature()));
        } else {
            lines.add(context.getString(R.string.forecast_temperature_feels_like,
                    entry.getAirTemperature(), entry.getFeelsLikeTemperature()));
        }
        if (!Double.isNaN(entry.getWindSpeed())) {
            if (Double.isNaN(entry.getWindGust())) {
                lines.add(context.getString(R.string.forecast_wind, entry.getWindSpeed()));
            } else {
                lines.add(context.getString(R.string.forecast_wind_with_gusts,
                        entry.getWindSpeed(), entry.getWindGust()));
            }
        }
        if (!Double.isNaN(entry.getRelativeHumidity())) {
            lines.add(context.getString(R.string.forecast_humidity, entry.getRelativeHumidity()));
        }
        if (!Double.isNaN(entry.getTotalPrecipitation())) {
            lines.add(context.getString(R.string.forecast_precipitation,
                    entry.getTotalPrecipitation()));
        }
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            if (text.length() > 0) {
                text.append('\n');
            }
            text.append(line);
        }
        return text.toString();
    }
}
