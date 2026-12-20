package com.example.meteomap.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import androidx.annotation.NonNull;

import com.example.meteomap.model.Place;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MeteoRepositoryTest {

    /** Records requested URLs and answers with a fixed body. */
    private static final class RecordingFetcher implements HttpFetcher {
        final List<String> requestedUrls = new ArrayList<>();
        private final String body;

        RecordingFetcher(String body) {
            this.body = body;
        }

        @NonNull
        @Override
        public String fetch(@NonNull String url) {
            requestedUrls.add(url);
            return body;
        }
    }

    private static final SessionProvider SIGNED_IN = () -> {
    };
    private static final SessionProvider SIGNED_OUT = () -> {
        throw new NotAuthenticatedException();
    };

    @Test
    public void loadPlaces_withoutSignedInUser_doesNotCallApi() throws Exception {
        RecordingFetcher fetcher = new RecordingFetcher("[]");
        MeteoRepository repository =
                new MeteoRepository(fetcher, SIGNED_OUT, new MeteoJsonParser());

        try {
            repository.loadPlaces();
            fail("Expected NotAuthenticatedException");
        } catch (NotAuthenticatedException expected) {
            assertTrue(fetcher.requestedUrls.isEmpty());
        }
    }

    @Test
    public void loadForecast_withoutSignedInUser_doesNotCallApi() throws Exception {
        RecordingFetcher fetcher = new RecordingFetcher("{}");
        MeteoRepository repository =
                new MeteoRepository(fetcher, SIGNED_OUT, new MeteoJsonParser());

        try {
            repository.loadLongTermForecast("vilnius");
            fail("Expected NotAuthenticatedException");
        } catch (NotAuthenticatedException expected) {
            assertTrue(fetcher.requestedUrls.isEmpty());
        }
    }

    @Test
    public void loadPlaces_withSignedInUser_requestsPlacesEndpoint() throws Exception {
        RecordingFetcher fetcher = new RecordingFetcher("[{\"code\":\"a\",\"name\":\"A\","
                + "\"administrativeDivision\":\"D\","
                + "\"coordinates\":{\"latitude\":55.0,\"longitude\":24.0}}]");
        MeteoRepository repository =
                new MeteoRepository(fetcher, SIGNED_IN, new MeteoJsonParser());

        List<Place> places = repository.loadPlaces();

        assertEquals(1, places.size());
        assertEquals("https://api.meteo.lt/v1/places", fetcher.requestedUrls.get(0));
    }

    @Test
    public void loadForecast_withSignedInUser_requestsLongTermForecastOfPlace() throws Exception {
        RecordingFetcher fetcher = new RecordingFetcher("{\"forecastTimestamps\":[]}");
        MeteoRepository repository =
                new MeteoRepository(fetcher, SIGNED_IN, new MeteoJsonParser());

        repository.loadLongTermForecast("vilnius");

        assertEquals("https://api.meteo.lt/v1/places/vilnius/forecasts/long-term",
                fetcher.requestedUrls.get(0));
    }

    @Test
    public void loadPlaces_whenSessionCannotBeVerified_doesNotCallApi() throws Exception {
        RecordingFetcher fetcher = new RecordingFetcher("[]");
        SessionProvider unverifiable = () -> {
            throw new IOException("Session check failed");
        };
        MeteoRepository repository =
                new MeteoRepository(fetcher, unverifiable, new MeteoJsonParser());

        try {
            repository.loadPlaces();
            fail("Expected IOException");
        } catch (IOException expected) {
            assertTrue(fetcher.requestedUrls.isEmpty());
        }
    }
}
