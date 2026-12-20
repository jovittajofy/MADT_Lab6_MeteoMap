package com.example.meteomap.map;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.annotation.WorkerThread;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.meteomap.R;
import com.example.meteomap.data.MeteoDataException;
import com.example.meteomap.data.MeteoRepository;
import com.example.meteomap.data.NotAuthenticatedException;
import com.example.meteomap.model.ForecastEntry;
import com.example.meteomap.model.Place;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Downloads places and forecasts on background threads and keeps them, together with the
 * current filter, across configuration changes. All LiveData values are set on the main thread.
 */
public class MapViewModel extends ViewModel {

    private static final String TAG = "MapViewModel";
    private static final Locale LITHUANIAN = new Locale("lt", "LT");

    private final MeteoRepository repository;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final MutableLiveData<PlacesState> placesState = new MutableLiveData<>();
    private final MutableLiveData<List<Place>> filteredPlaces = new MutableLiveData<>();
    private final MutableLiveData<List<String>> divisions =
            new MutableLiveData<>(Collections.<String>emptyList());
    private final MutableLiveData<ForecastState> forecastState = new MutableLiveData<>();

    private List<Place> allPlaces = Collections.emptyList();
    @Nullable
    private String divisionFilter;
    @NonNull
    private String nameQuery = "";
    @Nullable
    private String selectedPlaceCode;

    public MapViewModel(@NonNull MeteoRepository repository) {
        this.repository = repository;
    }

    @NonNull
    public LiveData<PlacesState> getPlacesState() {
        return placesState;
    }

    @NonNull
    public LiveData<List<Place>> getFilteredPlaces() {
        return filteredPlaces;
    }

    @NonNull
    public LiveData<List<String>> getDivisions() {
        return divisions;
    }

    /**
     * Forecast of the selected place, or null when no place is selected.
     */
    @NonNull
    public LiveData<ForecastState> getForecastState() {
        return forecastState;
    }

    public int getTotalPlaceCount() {
        return allPlaces.size();
    }

    @Nullable
    public String getDivisionFilter() {
        return divisionFilter;
    }

    /**
     * Downloads the places unless they were already downloaded or are being downloaded.
     */
    public void loadPlacesIfNeeded() {
        PlacesState state = placesState.getValue();
        if (state == null || state.getStatus() == PlacesState.Status.ERROR) {
            loadPlaces();
        }
    }

    /**
     * Downloads the places again, keeping the current filter.
     */
    public void refresh() {
        PlacesState state = placesState.getValue();
        if (state == null || state.getStatus() != PlacesState.Status.LOADING) {
            loadPlaces();
        }
    }

    /**
     * Sets the division filter; null means all divisions. Returns whether the filter changed.
     */
    public boolean setDivisionFilter(@Nullable String division) {
        if (Objects.equals(divisionFilter, division)) {
            return false;
        }
        divisionFilter = division;
        applyFilter();
        return true;
    }

    /**
     * Sets the name search text. Returns whether the filter changed.
     */
    public boolean setNameQuery(@Nullable String query) {
        String newQuery = query == null ? "" : query.trim();
        if (nameQuery.equals(newQuery)) {
            return false;
        }
        nameQuery = newQuery;
        applyFilter();
        return true;
    }

    /**
     * Selects a place and downloads its long-term forecast in the background.
     */
    public void selectPlace(@NonNull Place place) {
        final String placeCode = place.getCode();
        selectedPlaceCode = placeCode;
        forecastState.setValue(ForecastState.loading(place));
        executor.execute(() -> {
            ForecastState result =
                    loadForecastState(repository, place, System.currentTimeMillis());
            mainHandler.post(() -> {
                // Ignore answers for a place that is no longer selected
                if (placeCode.equals(selectedPlaceCode)) {
                    forecastState.setValue(result);
                }
            });
        });
    }

    /**
     * Downloads the forecast of {@code place} and turns the outcome into a state. Never throws:
     * an unexpected runtime error becomes an error state instead of crashing the worker thread.
     */
    @WorkerThread
    @NonNull
    static ForecastState loadForecastState(@NonNull MeteoRepository repository,
                                           @NonNull Place place, long nowUtcMillis) {
        try {
            List<ForecastEntry> entries = repository.loadLongTermForecast(place.getCode());
            ForecastEntry current = ForecastSelector.selectCurrent(entries, nowUtcMillis);
            return current == null
                    ? ForecastState.error(place, R.string.error_forecast_empty)
                    : ForecastState.loaded(place, current);
        } catch (NotAuthenticatedException e) {
            return ForecastState.error(place, R.string.error_not_signed_in);
        } catch (IOException e) {
            return ForecastState.error(place, R.string.error_network);
        } catch (MeteoDataException e) {
            return ForecastState.error(place, R.string.error_data);
        } catch (RuntimeException e) {
            Log.e(TAG, "Unexpected error while loading the forecast of " + place.getCode(), e);
            return ForecastState.error(place, R.string.error_unexpected);
        }
    }

    public void clearSelection() {
        selectedPlaceCode = null;
        forecastState.setValue(null);
    }

    private void loadPlaces() {
        placesState.setValue(PlacesState.loading());
        executor.execute(() -> {
            try {
                List<Place> places = repository.loadPlaces();
                List<String> sortedDivisions = PlaceFilter.distinctDivisions(places, LITHUANIAN);
                mainHandler.post(() -> onPlacesLoaded(places, sortedDivisions));
            } catch (NotAuthenticatedException e) {
                mainHandler.post(() -> placesState.setValue(PlacesState.notAuthenticated()));
            } catch (IOException e) {
                postPlacesError(R.string.error_network);
            } catch (MeteoDataException e) {
                postPlacesError(R.string.error_data);
            } catch (RuntimeException e) {
                // Without this the worker thread would die, crashing the app or leaving the
                // progress bar spinning
                Log.e(TAG, "Unexpected error while loading the places", e);
                postPlacesError(R.string.error_unexpected);
            }
        });
    }

    private void onPlacesLoaded(@NonNull List<Place> places, @NonNull List<String> sortedDivisions) {
        allPlaces = Collections.unmodifiableList(places);
        if (divisionFilter != null && !sortedDivisions.contains(divisionFilter)) {
            divisionFilter = null;
        }
        divisions.setValue(sortedDivisions);
        applyFilter();
        placesState.setValue(PlacesState.loaded());
    }

    private void postPlacesError(@StringRes int message) {
        mainHandler.post(() -> placesState.setValue(PlacesState.error(message)));
    }

    private void applyFilter() {
        filteredPlaces.setValue(PlaceFilter.filter(allPlaces, divisionFilter, nameQuery));
    }

    @Override
    protected void onCleared() {
        executor.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);
    }

    /**
     * Creates {@link MapViewModel} instances with their repository.
     */
    public static final class Factory implements ViewModelProvider.Factory {

        private final MeteoRepository repository;

        public Factory(@NonNull MeteoRepository repository) {
            this.repository = repository;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(MapViewModel.class)) {
                return (T) new MapViewModel(repository);
            }
            throw new IllegalArgumentException("Unknown ViewModel class " + modelClass.getName());
        }
    }
}
