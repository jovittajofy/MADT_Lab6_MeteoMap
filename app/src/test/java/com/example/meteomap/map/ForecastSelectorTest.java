package com.example.meteomap.map;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import com.example.meteomap.model.ForecastEntry;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ForecastSelectorTest {

    private static final long HOUR = 3_600_000L;
    private static final long START = 1_797_796_800_000L;

    private static ForecastEntry entryAt(long time) {
        return new ForecastEntry(time, 0, 0, 0, 0, 0, 0, "clear");
    }

    private final ForecastEntry first = entryAt(START);
    private final ForecastEntry second = entryAt(START + HOUR);
    private final ForecastEntry third = entryAt(START + 2 * HOUR);
    private final List<ForecastEntry> entries = Arrays.asList(first, second, third);

    @Test
    public void selectCurrent_returnsEntryOfCurrentHour() {
        assertSame(second, ForecastSelector.selectCurrent(entries, START + HOUR + 30 * 60_000L));
        assertSame(second, ForecastSelector.selectCurrent(entries, START + HOUR));
    }

    @Test
    public void selectCurrent_beforeFirstEntry_returnsEarliest() {
        assertSame(first, ForecastSelector.selectCurrent(entries, START - HOUR));
    }

    @Test
    public void selectCurrent_afterLastEntry_returnsLast() {
        assertSame(third, ForecastSelector.selectCurrent(entries, START + 10 * HOUR));
    }

    @Test
    public void selectCurrent_emptyList_returnsNull() {
        assertNull(ForecastSelector.selectCurrent(
                Collections.<ForecastEntry>emptyList(), START));
    }
}
