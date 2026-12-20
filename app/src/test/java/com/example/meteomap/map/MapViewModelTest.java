package com.example.meteomap.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import com.example.meteomap.R;
import com.example.meteomap.data.MeteoJsonParser;
import com.example.meteomap.data.MeteoRepository;
import com.example.meteomap.data.NotAuthenticatedException;
import com.example.meteomap.data.SessionProvider;
import com.example.meteomap.model.Place;

import org.junit.Test;

public class MapViewModelTest {

    private static final Place VILNIUS =
            new Place("vilnius", "Vilnius", "Vilniaus miesto savivaldybė", 54.68, 25.28);
    private static final SessionProvider SIGNED_IN = () -> {
    };

    @Test
    public void loadForecastState_runtimeError_returnsErrorStateInsteadOfThrowing() {
        MeteoRepository repository = new MeteoRepository(url -> {
            throw new IllegalStateException("Unexpected failure");
        }, SIGNED_IN, new MeteoJsonParser());

        ForecastState state = MapViewModel.loadForecastState(repository, VILNIUS, 0L);

        assertEquals(ForecastState.Status.ERROR, state.getStatus());
        assertEquals(R.string.error_unexpected, state.getErrorMessage());
    }

    @Test
    public void loadForecastState_signedOut_returnsNotSignedInError() {
        MeteoRepository repository = new MeteoRepository(url -> "{}", () -> {
            throw new NotAuthenticatedException();
        }, new MeteoJsonParser());

        ForecastState state = MapViewModel.loadForecastState(repository, VILNIUS, 0L);

        assertEquals(ForecastState.Status.ERROR, state.getStatus());
        assertEquals(R.string.error_not_signed_in, state.getErrorMessage());
    }

    @Test
    public void loadForecastState_validResponse_returnsLoadedState() {
        String json = "{\"forecastTimestamps\":[{\"forecastTimeUtc\":\"2024-05-01 12:00:00\","
                + "\"airTemperature\":14.5,\"conditionCode\":\"clear\"}]}";
        MeteoRepository repository =
                new MeteoRepository(url -> json, SIGNED_IN, new MeteoJsonParser());

        ForecastState state = MapViewModel.loadForecastState(repository, VILNIUS, 0L);

        assertEquals(ForecastState.Status.LOADED, state.getStatus());
        assertNotNull(state.getEntry());
        assertEquals(14.5, state.getEntry().getAirTemperature(), 0.0);
    }
}
