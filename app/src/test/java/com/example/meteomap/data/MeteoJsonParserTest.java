package com.example.meteomap.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.meteomap.model.ForecastEntry;
import com.example.meteomap.model.Place;

import org.junit.Test;

import java.util.List;

public class MeteoJsonParserTest {

    private static final String PLACES_JSON = "["
            + "{\"code\":\"vilnius\",\"name\":\"Vilnius\","
            + "\"administrativeDivision\":\"Vilniaus miesto savivaldyb\\u0117\",\"countryCode\":\"LT\","
            + "\"coordinates\":{\"latitude\":54.68705,\"longitude\":25.28291}},"
            + "{\"code\":\"no-coordinates\",\"name\":\"Nowhere\",\"administrativeDivision\":\"X\"},"
            + "{\"code\":\"siauliai\",\"name\":\"\\u0160iauliai\","
            + "\"coordinates\":{\"latitude\":55.9349,\"longitude\":23.3137}}"
            + "]";

    private static final String FORECAST_JSON = "{\"place\":{\"code\":\"vilnius\"},"
            + "\"forecastType\":\"long-term\",\"forecastTimestamps\":["
            + "{\"forecastTimeUtc\":\"2026-12-20 20:00:00\",\"airTemperature\":1.4,"
            + "\"feelsLikeTemperature\":-2.6,\"windSpeed\":4,\"windGust\":7,"
            + "\"relativeHumidity\":95,\"totalPrecipitation\":0,\"conditionCode\":\"clear\"},"
            + "{\"forecastTimeUtc\":\"2026-12-20 21:00:00\",\"airTemperature\":1.2,"
            + "\"conditionCode\":null}"
            + "]}";

    private final MeteoJsonParser parser = new MeteoJsonParser();

    @Test
    public void parsePlaces_readsFieldsAndSkipsPlacesWithoutCoordinates() throws Exception {
        List<Place> places = parser.parsePlaces(PLACES_JSON);

        assertEquals(2, places.size());
        Place vilnius = places.get(0);
        assertEquals("vilnius", vilnius.getCode());
        assertEquals("Vilnius", vilnius.getName());
        assertEquals("Vilniaus miesto savivaldybė", vilnius.getAdministrativeDivision());
        assertEquals(54.68705, vilnius.getLatitude(), 1e-9);
        assertEquals(25.28291, vilnius.getLongitude(), 1e-9);
    }

    @Test
    public void parsePlaces_missingDivisionBecomesEmptyString() throws Exception {
        List<Place> places = parser.parsePlaces(PLACES_JSON);

        assertEquals("Šiauliai", places.get(1).getName());
        assertEquals("", places.get(1).getAdministrativeDivision());
    }

    @Test(expected = MeteoDataException.class)
    public void parsePlaces_invalidJsonThrows() throws Exception {
        parser.parsePlaces("{not json");
    }

    @Test
    public void parseForecast_readsTimestampsAsUtc() throws Exception {
        List<ForecastEntry> entries = parser.parseForecast(FORECAST_JSON);

        assertEquals(2, entries.size());
        ForecastEntry first = entries.get(0);
        // 2026-12-20 20:00:00 UTC
        assertEquals(1797796800000L, first.getForecastTimeUtcMillis());
        assertEquals(1.4, first.getAirTemperature(), 1e-9);
        assertEquals(-2.6, first.getFeelsLikeTemperature(), 1e-9);
        assertEquals(4.0, first.getWindSpeed(), 1e-9);
        assertEquals(7.0, first.getWindGust(), 1e-9);
        assertEquals(95.0, first.getRelativeHumidity(), 1e-9);
        assertEquals("clear", first.getConditionCode());
        assertEquals(3_600_000L,
                entries.get(1).getForecastTimeUtcMillis() - first.getForecastTimeUtcMillis());
    }

    @Test
    public void parseForecast_missingOptionalValuesAreNaNAndNullCondition() throws Exception {
        ForecastEntry second = parser.parseForecast(FORECAST_JSON).get(1);

        assertTrue(Double.isNaN(second.getFeelsLikeTemperature()));
        assertTrue(Double.isNaN(second.getWindSpeed()));
        assertNull(second.getConditionCode());
    }

    @Test(expected = MeteoDataException.class)
    public void parseForecast_missingTimestampsThrows() throws Exception {
        parser.parseForecast("{\"place\":{}}");
    }
}
