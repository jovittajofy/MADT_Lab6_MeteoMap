package com.example.meteomap.map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.meteomap.model.Place;

import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * Filters places by administrative division and by name.
 */
public final class PlaceFilter {

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");

    private PlaceFilter() {
    }

    /**
     * Returns the places that belong to {@code division} (or any division when it is null)
     * and whose name contains {@code nameQuery}, ignoring case and diacritics
     * (so "siauliai" matches "Šiauliai").
     */
    @NonNull
    public static List<Place> filter(@NonNull List<Place> places, @Nullable String division,
                                     @Nullable String nameQuery) {
        String normalizedQuery = normalize(nameQuery == null ? "" : nameQuery.trim());
        List<Place> result = new ArrayList<>();
        for (Place place : places) {
            if (division != null && !division.equals(place.getAdministrativeDivision())) {
                continue;
            }
            if (!normalizedQuery.isEmpty()
                    && !normalize(place.getName()).contains(normalizedQuery)) {
                continue;
            }
            result.add(place);
        }
        return result;
    }

    /**
     * Returns the distinct, non-empty administrative divisions sorted for the given locale.
     */
    @NonNull
    public static List<String> distinctDivisions(@NonNull List<Place> places,
                                                 @NonNull Locale locale) {
        Set<String> divisions = new TreeSet<>(Collator.getInstance(locale));
        for (Place place : places) {
            if (!place.getAdministrativeDivision().isEmpty()) {
                divisions.add(place.getAdministrativeDivision());
            }
        }
        return Collections.unmodifiableList(new ArrayList<>(divisions));
    }

    @NonNull
    static String normalize(@NonNull String text) {
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        return COMBINING_MARKS.matcher(decomposed).replaceAll("").toLowerCase(Locale.ROOT);
    }
}
