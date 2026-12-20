package com.example.meteomap;

import android.app.Application;

import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;

import java.io.File;

/**
 * Configures osmdroid once for the whole process.
 */
public class MeteoMapApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        configureOsmdroid();
    }

    private void configureOsmdroid() {
        IConfigurationProvider configuration = Configuration.getInstance();
        configuration.load(this, getSharedPreferences(getPackageName() + ".osmdroid", MODE_PRIVATE));
        // The OpenStreetMap tile usage policy requires an identifying user agent
        configuration.setUserAgentValue(getUserAgent());
        File osmdroidDirectory = new File(getCacheDir(), "osmdroid");
        configuration.setOsmdroidBasePath(osmdroidDirectory);
        configuration.setOsmdroidTileCache(new File(osmdroidDirectory, "tiles"));
    }

    /**
     * User agent sent to OpenStreetMap tile servers and the Meteo.lt API.
     */
    public static String getUserAgent() {
        return BuildConfig.APPLICATION_ID + "/" + BuildConfig.VERSION_NAME;
    }
}
