package com.example.meteomap.data;

import androidx.annotation.NonNull;
import androidx.annotation.WorkerThread;

import com.example.meteomap.model.ForecastEntry;
import com.example.meteomap.model.Place;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;

/**
 * Access to the Meteo.lt API. Every request first verifies that a user is signed in with a
 * valid session, so unauthenticated users can never reach the API.
 */
public final class MeteoRepository {

    public static final String BASE_URL = "https://api.meteo.lt/v1";

    private final HttpFetcher httpFetcher;
    private final SessionProvider sessionProvider;
    private final MeteoJsonParser parser;

    public MeteoRepository(@NonNull HttpFetcher httpFetcher,
                           @NonNull SessionProvider sessionProvider,
                           @NonNull MeteoJsonParser parser) {
        this.httpFetcher = httpFetcher;
        this.sessionProvider = sessionProvider;
        this.parser = parser;
    }

    @WorkerThread
    @NonNull
    public List<Place> loadPlaces()
            throws NotAuthenticatedException, IOException, MeteoDataException {
        requireSignedInUser();
        return parser.parsePlaces(httpFetcher.fetch(BASE_URL + "/places"));
    }

    @WorkerThread
    @NonNull
    public List<ForecastEntry> loadLongTermForecast(@NonNull String placeCode)
            throws NotAuthenticatedException, IOException, MeteoDataException {
        requireSignedInUser();
        String url = BASE_URL + "/places/" + encodePathSegment(placeCode)
                + "/forecasts/long-term";
        return parser.parseForecast(httpFetcher.fetch(url));
    }

    private void requireSignedInUser() throws NotAuthenticatedException, IOException {
        sessionProvider.verifySignedInUser();
    }

    @NonNull
    private static String encodePathSegment(@NonNull String value)
            throws UnsupportedEncodingException {
        return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
    }
}
