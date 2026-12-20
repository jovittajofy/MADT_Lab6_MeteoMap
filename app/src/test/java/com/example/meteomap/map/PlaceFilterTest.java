package com.example.meteomap.map;

import static org.junit.Assert.assertEquals;

import com.example.meteomap.model.Place;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class PlaceFilterTest {

    private static final String KAUNAS_DISTRICT = "Kauno rajono savivaldybė";
    private static final String SIAULIAI_CITY = "Šiaulių miesto savivaldybė";
    private static final String ALYTUS_CITY = "Alytaus miesto savivaldybė";

    private final List<Place> places = Arrays.asList(
            new Place("garliava", "Garliava", KAUNAS_DISTRICT, 54.82, 23.87),
            new Place("akademija", "Akademija", KAUNAS_DISTRICT, 54.89, 23.82),
            new Place("siauliai", "Šiauliai", SIAULIAI_CITY, 55.93, 23.31),
            new Place("alytus", "Alytus", ALYTUS_CITY, 54.40, 24.05),
            new Place("unknown", "Nowhere", "", 55.0, 24.0));

    @Test
    public void filter_withoutCriteria_returnsAllPlaces() {
        assertEquals(5, PlaceFilter.filter(places, null, null).size());
        assertEquals(5, PlaceFilter.filter(places, null, "   ").size());
    }

    @Test
    public void filter_byDivision_returnsOnlyThatDivision() {
        List<Place> result = PlaceFilter.filter(places, KAUNAS_DISTRICT, "");

        assertEquals(2, result.size());
        assertEquals("garliava", result.get(0).getCode());
        assertEquals("akademija", result.get(1).getCode());
    }

    @Test
    public void filter_byName_ignoresCaseAndDiacritics() {
        assertEquals("siauliai", PlaceFilter.filter(places, null, "SIAUL").get(0).getCode());
        assertEquals("siauliai", PlaceFilter.filter(places, null, "šiau").get(0).getCode());
        assertEquals(1, PlaceFilter.filter(places, null, "šiau").size());
    }

    @Test
    public void filter_byDivisionAndName_combinesBothCriteria() {
        assertEquals(1, PlaceFilter.filter(places, KAUNAS_DISTRICT, "aka").size());
        assertEquals(0, PlaceFilter.filter(places, KAUNAS_DISTRICT, "alytus").size());
    }

    @Test
    public void distinctDivisions_areUniqueSortedAndSkipEmpty() {
        List<String> divisions =
                PlaceFilter.distinctDivisions(places, new Locale("lt", "LT"));

        assertEquals(Arrays.asList(ALYTUS_CITY, KAUNAS_DISTRICT, SIAULIAI_CITY), divisions);
    }
}
