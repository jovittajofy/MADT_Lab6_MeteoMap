package com.example.meteomap.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.meteomap.model.ForecastEntry;
import com.example.meteomap.model.Place;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Converts Meteo.lt JSON responses into model objects.
 */
public final class MeteoJsonParser {

    private static final String FORECAST_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * Parses the response of {@code /v1/places}. Places without coordinates are skipped.
     */
    @NonNull
    public List<Place> parsePlaces(@NonNull String json) throws MeteoDataException {
        try {
            JSONArray array = new JSONArray(json);
            List<Place> places = new ArrayList<>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                JSONObject coordinates = item.optJSONObject("coordinates");
                if (coordinates == null
                        || !coordinates.has("latitude") || !coordinates.has("longitude")) {
                    continue;
                }
                places.add(new Place(
                        item.getString("code"),
                        item.getString("name"),
                        item.optString("administrativeDivision", ""),
                        coordinates.getDouble("latitude"),
                        coordinates.getDouble("longitude")));
            }
            return places;
        } catch (JSONException e) {
            throw new MeteoDataException("Invalid places JSON", e);
        }
    }

    /**
     * Parses the {@code forecastTimestamps} of {@code /v1/places/{code}/forecasts/long-term}.
     */
    @NonNull
    public List<ForecastEntry> parseForecast(@NonNull String json) throws MeteoDataException {
        try {
            JSONObject root = new JSONObject(json);
            JSONArray timestamps = root.getJSONArray("forecastTimestamps");
            SimpleDateFormat timeFormat = createUtcTimeFormat();
            List<ForecastEntry> entries = new ArrayList<>(timestamps.length());
            for (int i = 0; i < timestamps.length(); i++) {
                JSONObject item = timestamps.getJSONObject(i);
                entries.add(new ForecastEntry(
                        parseUtcTime(timeFormat, item.getString("forecastTimeUtc")),
                        item.getDouble("airTemperature"),
                        item.optDouble("feelsLikeTemperature", Double.NaN),
                        item.optDouble("windSpeed", Double.NaN),
                        item.optDouble("windGust", Double.NaN),
                        item.optDouble("relativeHumidity", Double.NaN),
                        item.optDouble("totalPrecipitation", Double.NaN),
                        optNullableString(item, "conditionCode")));
            }
            return entries;
        } catch (JSONException | ParseException e) {
            throw new MeteoDataException("Invalid forecast JSON", e);
        }
    }

    @NonNull
    private static SimpleDateFormat createUtcTimeFormat() {
        SimpleDateFormat format = new SimpleDateFormat(FORECAST_TIME_PATTERN, Locale.ROOT);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        format.setLenient(false);
        return format;
    }

    private static long parseUtcTime(@NonNull SimpleDateFormat format, @NonNull String value)
            throws ParseException {
        Date date = format.parse(value);
        if (date == null) {
            throw new ParseException("Unparseable date: " + value, 0);
        }
        return date.getTime();
    }

    @Nullable
    private static String optNullableString(@NonNull JSONObject item, @NonNull String key) {
        if (item.isNull(key)) {
            return null;
        }
        String value = item.optString(key, "");
        return value.isEmpty() || "null".equals(value) ? null : value;
    }
}
