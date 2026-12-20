package com.example.meteomap.map;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.meteomap.MeteoMapApplication;
import com.example.meteomap.R;
import com.example.meteomap.auth.FirebaseSessionProvider;
import com.example.meteomap.auth.LoginActivity;
import com.example.meteomap.data.HttpUrlConnectionFetcher;
import com.example.meteomap.data.MeteoJsonParser;
import com.example.meteomap.data.MeteoRepository;
import com.example.meteomap.model.ForecastEntry;
import com.example.meteomap.model.Place;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

import org.osmdroid.api.IGeoPoint;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.CopyrightOverlay;
import org.osmdroid.views.overlay.simplefastpoint.LabelledGeoPoint;
import org.osmdroid.views.overlay.simplefastpoint.SimpleFastPointOverlay;
import org.osmdroid.views.overlay.simplefastpoint.SimpleFastPointOverlayOptions;
import org.osmdroid.views.overlay.simplefastpoint.SimplePointTheme;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Shows the Meteo.lt places on an OpenStreetMap map with division and name filters.
 * Only reachable by signed-in users.
 */
public class MapActivity extends AppCompatActivity {

    private static final GeoPoint LITHUANIA_CENTER = new GeoPoint(55.17, 23.88);
    private static final double DEFAULT_ZOOM = 7.0;
    private static final double MIN_ZOOM = 6.0;
    private static final double MAX_ZOOM = 18.0;
    private static final double SINGLE_PLACE_ZOOM = 12.0;
    private static final int ZOOM_PADDING_PX = 80;
    private static final int MIN_ZOOM_FOR_LABELS = 11;
    private static final long SEARCH_DEBOUNCE_MILLIS = 300;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());

    private MapViewModel viewModel;
    private MapView mapView;
    private Spinner divisionSpinner;
    private TextInputEditText searchInput;
    private TextView placeCountText;
    private ProgressBar placesProgress;
    private View errorPanel;
    private TextView errorText;
    private View detailsCard;
    private TextView detailsName;
    private TextView detailsDivision;
    private TextView detailsForecast;
    private ProgressBar detailsProgress;

    @Nullable
    private SimpleFastPointOverlay pointOverlay;
    private List<Place> displayedPlaces = Collections.emptyList();
    private List<String> spinnerDivisions = Collections.emptyList();
    private ForecastFormatter forecastFormatter;
    /** Set when the user changes a filter, so the map zooms to the matching places. */
    private boolean zoomToResultsPending;
    @Nullable
    private Runnable pendingSearch;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        if (firebaseAuth.getCurrentUser() == null) {
            openLogin();
            return;
        }

        setContentView(R.layout.activity_map);
        bindViews();
        forecastFormatter = new ForecastFormatter(this);

        MeteoRepository repository = new MeteoRepository(
                new HttpUrlConnectionFetcher(MeteoMapApplication.getUserAgent()),
                new FirebaseSessionProvider(firebaseAuth),
                new MeteoJsonParser());
        viewModel = new ViewModelProvider(this, new MapViewModel.Factory(repository))
                .get(MapViewModel.class);

        setUpMap();
        setUpFilters();
        findViewById(R.id.button_retry).setOnClickListener(view -> viewModel.refresh());
        findViewById(R.id.button_close_details).setOnClickListener(view -> {
            viewModel.clearSelection();
            if (pointOverlay != null) {
                pointOverlay.setSelectedPoint(null);
                mapView.invalidate();
            }
        });

        viewModel.getPlacesState().observe(this, this::renderPlacesState);
        viewModel.getDivisions().observe(this, this::renderDivisions);
        viewModel.getFilteredPlaces().observe(this, this::renderPlaces);
        viewModel.getForecastState().observe(this, this::renderForecast);
        viewModel.loadPlacesIfNeeded();
    }

    private void bindViews() {
        mapView = findViewById(R.id.map_view);
        divisionSpinner = findViewById(R.id.spinner_division);
        searchInput = findViewById(R.id.input_search);
        placeCountText = findViewById(R.id.text_place_count);
        placesProgress = findViewById(R.id.progress_places);
        errorPanel = findViewById(R.id.panel_error);
        errorText = findViewById(R.id.text_error);
        detailsCard = findViewById(R.id.card_details);
        detailsName = findViewById(R.id.text_details_name);
        detailsDivision = findViewById(R.id.text_details_division);
        detailsForecast = findViewById(R.id.text_details_forecast);
        detailsProgress = findViewById(R.id.progress_details);
    }

    private void setUpMap() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.setTilesScaledToDpi(true);
        mapView.setMinZoomLevel(MIN_ZOOM);
        mapView.setMaxZoomLevel(MAX_ZOOM);
        mapView.getZoomController()
                .setVisibility(CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT);
        mapView.getController().setZoom(DEFAULT_ZOOM);
        mapView.getController().setCenter(LITHUANIA_CENTER);
        mapView.getOverlays().add(new CopyrightOverlay(this));
    }

    private void setUpFilters() {
        divisionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String division = position == 0 ? null : spinnerDivisions.get(position - 1);
                if (viewModel.setDivisionFilter(division)) {
                    zoomToResultsPending = true;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Keep the current filter
            }
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                // Not needed
            }

            @Override
            public void afterTextChanged(Editable text) {
                scheduleSearch(text.toString());
            }
        });
    }

    private void scheduleSearch(@NonNull String query) {
        if (pendingSearch != null) {
            searchHandler.removeCallbacks(pendingSearch);
        }
        pendingSearch = () -> {
            if (viewModel.setNameQuery(query)) {
                zoomToResultsPending = true;
            }
        };
        searchHandler.postDelayed(pendingSearch, SEARCH_DEBOUNCE_MILLIS);
    }

    private void renderPlacesState(@NonNull PlacesState state) {
        placesProgress.setVisibility(
                state.getStatus() == PlacesState.Status.LOADING ? View.VISIBLE : View.GONE);
        switch (state.getStatus()) {
            case ERROR:
                errorText.setText(state.getErrorMessage());
                errorPanel.setVisibility(View.VISIBLE);
                break;
            case NOT_AUTHENTICATED:
                openLogin();
                break;
            case LOADING:
            case LOADED:
            default:
                errorPanel.setVisibility(View.GONE);
                break;
        }
    }

    private void renderDivisions(@NonNull List<String> divisions) {
        spinnerDivisions = divisions;
        List<String> items = new ArrayList<>(divisions.size() + 1);
        items.add(getString(R.string.filter_all_divisions));
        items.addAll(divisions);
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        divisionSpinner.setAdapter(adapter);
        String selected = viewModel.getDivisionFilter();
        int selectedIndex = selected == null ? -1 : divisions.indexOf(selected);
        divisionSpinner.setSelection(selectedIndex + 1, false);
    }

    private void renderPlaces(@NonNull List<Place> places) {
        displayedPlaces = places;
        int total = viewModel.getTotalPlaceCount();
        placeCountText.setText(getResources().getQuantityString(
                R.plurals.places_shown, places.size(), places.size(), total));

        if (pointOverlay != null) {
            mapView.getOverlays().remove(pointOverlay);
            pointOverlay = null;
        }
        if (!places.isEmpty()) {
            pointOverlay = createPointOverlay(places);
            mapView.getOverlays().add(pointOverlay);
        }
        mapView.invalidate();

        if (zoomToResultsPending) {
            zoomToResultsPending = false;
            zoomToPlaces(places, total);
        }
    }

    @NonNull
    private SimpleFastPointOverlay createPointOverlay(@NonNull List<Place> places) {
        List<IGeoPoint> points = new ArrayList<>(places.size());
        for (Place place : places) {
            points.add(new LabelledGeoPoint(place.getLatitude(), place.getLongitude(),
                    place.getName()));
        }

        Paint pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pointPaint.setStyle(Paint.Style.FILL);
        pointPaint.setColor(ContextCompat.getColor(this, R.color.place_point));

        Paint selectedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectedPaint.setStyle(Paint.Style.STROKE);
        selectedPaint.setStrokeWidth(getResources().getDimension(R.dimen.selected_point_stroke));
        selectedPaint.setColor(ContextCompat.getColor(this, R.color.place_point_selected));

        Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setStyle(Paint.Style.FILL);
        labelPaint.setColor(Color.BLACK);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(getResources().getDimension(R.dimen.point_label_text_size));

        SimpleFastPointOverlayOptions options = SimpleFastPointOverlayOptions.getDefaultStyle()
                .setAlgorithm(SimpleFastPointOverlayOptions.RenderingAlgorithm.MAXIMUM_OPTIMIZATION)
                .setSymbol(SimpleFastPointOverlayOptions.Shape.CIRCLE)
                .setRadius(getResources().getDimension(R.dimen.point_radius))
                .setCellSize(getResources().getDimensionPixelSize(R.dimen.point_cell_size))
                .setIsClickable(true)
                .setPointStyle(pointPaint)
                .setSelectedPointStyle(selectedPaint)
                .setTextStyle(labelPaint)
                .setMinZoomShowLabels(MIN_ZOOM_FOR_LABELS);

        SimpleFastPointOverlay overlay =
                new SimpleFastPointOverlay(new SimplePointTheme(points, true), options);
        overlay.setOnClickListener((pointAdapter, index) -> {
            if (index != null && index >= 0 && index < displayedPlaces.size()) {
                viewModel.selectPlace(displayedPlaces.get(index));
            }
        });
        return overlay;
    }

    private void zoomToPlaces(@NonNull List<Place> places, int total) {
        if (places.isEmpty()) {
            return;
        }
        if (places.size() == total) {
            mapView.getController().animateTo(LITHUANIA_CENTER, DEFAULT_ZOOM, null);
            return;
        }
        if (places.size() == 1) {
            Place place = places.get(0);
            mapView.getController().animateTo(
                    new GeoPoint(place.getLatitude(), place.getLongitude()),
                    SINGLE_PLACE_ZOOM, null);
            return;
        }
        List<GeoPoint> geoPoints = new ArrayList<>(places.size());
        for (Place place : places) {
            geoPoints.add(new GeoPoint(place.getLatitude(), place.getLongitude()));
        }
        BoundingBox box = BoundingBox.fromGeoPointsSafe(geoPoints);
        mapView.post(() -> mapView.zoomToBoundingBox(box, true, ZOOM_PADDING_PX));
    }

    private void renderForecast(@Nullable ForecastState state) {
        if (state == null) {
            detailsCard.setVisibility(View.GONE);
            return;
        }
        detailsCard.setVisibility(View.VISIBLE);
        Place place = state.getPlace();
        detailsName.setText(place.getName());
        detailsDivision.setText(place.getAdministrativeDivision());
        detailsProgress.setVisibility(
                state.getStatus() == ForecastState.Status.LOADING ? View.VISIBLE : View.GONE);
        switch (state.getStatus()) {
            case LOADING:
                detailsForecast.setText(R.string.forecast_loading);
                break;
            case LOADED:
                ForecastEntry entry = state.getEntry();
                if (entry != null) {
                    detailsForecast.setText(forecastFormatter.format(entry));
                }
                break;
            case ERROR:
            default:
                detailsForecast.setText(state.getErrorMessage());
                break;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_map, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_refresh) {
            viewModel.refresh();
            return true;
        }
        if (itemId == R.id.action_sign_out) {
            FirebaseAuth.getInstance().signOut();
            openLogin();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (mapView != null) {
            mapView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        searchHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
