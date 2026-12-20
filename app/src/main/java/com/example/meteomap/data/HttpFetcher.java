package com.example.meteomap.data;

import androidx.annotation.NonNull;

import java.io.IOException;

/**
 * Downloads the body of a URL as text. Implementations block, so they must be
 * called from a background thread.
 */
public interface HttpFetcher {

    @NonNull
    String fetch(@NonNull String url) throws IOException;
}
