# Meteo Map: Meteo.lt weather places on a map, for signed-in users

**Meteo Map** is an Android app written in Java (MADT Lab #6, "XML/JSON data parsing
from the Web API"). After you sign in with an email and password (Firebase
Authentication), the app downloads the list of weather forecast places from the
**Meteo.lt API** and shows them as red dots on an **OpenStreetMap** map of Lithuania.

* **Filters:** about 2 400 places are too many to browse, so you can filter them by
  **administrative division** (municipality) and by **place name**.
* **Forecast:** tap a dot to see the current forecast for that place: the weather
  conditions, temperature, wind, humidity and precipitation.
* **Only signed-in users** can load data: every request to Meteo.lt first checks the
  user's session with Firebase.
* **Two languages:** English and Lithuanian. All texts are in `strings.xml`.

---

## Contents

1. [Requirements](#requirements)
2. [Setting up Firebase (google-services.json)](#setting-up-firebase-google-servicesjson)
3. [Building and running](#building-and-running)
4. [Using the app](#using-the-app)
5. [Messages you can see](#messages-you-can-see)
6. [Languages](#languages)
7. [Troubleshooting](#troubleshooting)
8. [For developers](#for-developers)
9. [Known limitations](#known-limitations)

---

## Requirements

* **Android Studio** (a version that supports Android Gradle Plugin 8.6), with the
  Android SDK 34 installed. Android Studio brings a suitable JDK (Java 17).
* A phone or emulator with **Android 7.0 (API 24) or newer** and an **internet
  connection**. The app targets Android 14 (API 34).
* A free **Firebase project** of your own (a Google account is needed), see the next
  section.

The app asks for no permissions apart from internet access. It does not use your
location.

---

## Setting up Firebase (google-services.json)

Sign-in uses **Firebase Authentication**. The Firebase configuration file
`app/google-services.json` is **not included in this repository** (it is listed in
`.gitignore`), so you have to create your own before the app can be built:

1. Open the [Firebase console](https://console.firebase.google.com/) and click
   **Create a project** (or **Add project**). Any name works, for example `MeteoMap`.
   Google Analytics is not needed.
2. In the project overview, click the **Android** icon (**Add app**) and enter the
   package name **`com.example.meteomap`** exactly. The nickname is optional, and the
   SHA-1 certificate is not needed for email/password sign-in. Click **Register app**.
3. Click **Download google-services.json** and save the file in the **`app/`** folder
   of this project, so the path is `MADT_Lab6_MeteoMap/app/google-services.json`.
   Skip the remaining "Add Firebase SDK" steps: the project already contains them.
4. In the Firebase console, open **Build → Authentication**, click **Get started**,
   open the **Sign-in method** tab, choose **Email/Password**, switch on
   **Enable** (the first switch) and click **Save**.

Users you create in the app appear under **Authentication → Users**. There you can
also disable or delete an account; the app then stops loading data for that user
(see [Signing out](#signing-out)).

If `google-services.json` is missing, the build stops with an error like
*File google-services.json is missing* (see [Troubleshooting](#troubleshooting)).

---

## Building and running

### In Android Studio

1. Put your `google-services.json` into `app/` (see above).
2. **File → Open** and choose the project folder `MADT_Lab6_MeteoMap`.
3. Wait until the Gradle sync is finished.
4. Choose a device (an emulator or a phone with USB debugging) and press **Run ▶**.

### From the command line

Run the commands in the project folder. On Windows use `gradlew.bat` (or `.\gradlew`
in PowerShell) instead of `./gradlew`.

| Command | What it does |
|---|---|
| `./gradlew assembleDebug` | Builds the app; the APK is `app/build/outputs/apk/debug/app-debug.apk` |
| `./gradlew installDebug` | Builds the app and installs it on the connected device |
| `./gradlew testDebugUnitTest` | Runs the unit tests on your computer (no device needed) |

---

## Using the app

### Creating an account and signing in

When you open the app for the first time, the **Sign in** screen shows the title
**Meteo Map**, the text *"Sign in to see Meteo.lt weather places on the map"*, the
fields **Email** and **Password**, and two buttons.

* **New user:** type your email and a password of **at least 6 characters**, then tap
  **Create account**. The account is created in your Firebase project and you are
  signed in at once.
* **Existing user:** type your email and password and tap **Sign in**.

While the request runs, a progress indicator is shown and the fields and buttons are
disabled. When it succeeds, the map opens.

The fields are checked before anything is sent. The message appears under the field:

| Message | Reason |
|---|---|
| Enter your email | The email field is empty |
| Enter a valid email address | The text is not an email address |
| Enter your password | The password field is empty |
| The password must have at least 6 characters | The password is too short |

Errors from Firebase appear at the bottom of the screen; see
[Messages you can see](#messages-you-can-see).

**You stay signed in.** The next time you open the app, it goes straight to the map
until you sign out.

### The map screen

The **Meteo.lt places** screen has, from top to bottom:

1. **Administrative division**: a drop-down list, **All divisions** by default.
2. **Search by place name**: a search field.
3. A line with the number of places shown, for example **"2444 of 2444 places shown"**
   (the numbers depend on the data from Meteo.lt; in December 2026 it had 2 444 places).
4. The **map**, centred on Lithuania. Every red dot is a Meteo.lt forecast place.

While the places are downloading, a progress circle is shown in the middle of the map.
The list of places is downloaded once and kept in memory while the app is open, so
turning the phone or changing filters does not download it again.

**Moving the map:** drag with one finger to move, pinch with two fingers (or use the
**+** / **−** buttons that appear when you touch the map) to zoom. Place names appear
next to the dots when you zoom in close (zoom level 11 or more). The map tiles come
from OpenStreetMap; the copyright notice is shown at the bottom of the map.

### Filtering the places

* **By division:** open the **Administrative division** list and choose a municipality,
  for example *Vilniaus miesto savivaldybė*. Only the places of that division are
  shown. Choose **All divisions** to show every place again. The divisions are sorted
  alphabetically in Lithuanian order.
* **By name:** type part of a place name into **Search by place name**. The search
  ignores upper/lower case and Lithuanian letters with diacritics, so `siau` finds
  *Šiauliai* (and also *Šiaulėnai*, because the name only has to contain the text).
  The list updates shortly after
  you stop typing. Clear the field to remove the name filter.
* **Both filters together:** a place is shown only when it matches the division **and**
  the name.

After you change a filter, the map zooms to the places that match: to all of them,
to a single place (if only one matches), or back to the whole of Lithuania (if all
places match). If nothing matches, the counter shows **"0 of … places shown"** and no
dots are drawn.

### Seeing the forecast for a place

1. Tap a red dot. The selected dot gets an outline, and a panel opens at the bottom of
   the screen with the place name and its administrative division.
2. While the forecast downloads, the panel shows **"Loading forecast…"**.
3. Then the panel shows the forecast for the **current hour** (Meteo.lt long-term
   forecast), for example:

   ```
   Forecast for 21 Dec 2026, 14:00
   Cloudy
   Temperature -1.5 °C, feels like -5.8 °C
   Wind 4.0 m/s, gusts up to 9.0 m/s
   Humidity 87 %
   Precipitation 0.0 mm
   ```

   The time is shown in your phone's time zone and date format. Lines for values that
   Meteo.lt does not give for this place are left out. If there is no forecast for
   the place, the panel says **"No forecast is available for this place"**.
4. Tap another dot to see its forecast, or tap the **×** button in the panel
   ("Close place details") to close it.

The forecast is downloaded again each time you tap a place, so it is always current.

### Refreshing the data

Tap **Refresh** in the top bar (or in the ⋮ menu, if there is no room) to download
the list of places from Meteo.lt again. Your filters are kept.

If a download fails, a card with the error message and a **Retry** button appears in
the middle of the map. Tap **Retry** after fixing the problem (for example, after
turning on the internet).

### Signing out

Open the **⋮** menu at the top right and tap **Sign out**. You return to the Sign in
screen. You can then sign in with another account.

You are also sent back to the Sign in screen automatically if Firebase no longer
accepts your session when the places are loaded, for example because the account was
disabled or deleted in the Firebase console.

---

## Messages you can see

All texts come from `app/src/main/res/values/strings.xml` (English) and
`values-lt/strings.xml` (Lithuanian).

### Sign in screen (at the bottom of the screen)

| Message | When it appears |
|---|---|
| Wrong email or password | The email is not registered or the password is wrong |
| An account with this email already exists | You tap Create account with an email that is already registered; use Sign in instead |
| The password is too weak | Firebase rejected the password when creating an account |
| No connection to the authentication service | No internet connection, or Firebase can't be reached |
| Too many attempts. Try again later | Firebase blocked sign-in for a while after many failed attempts |
| Authentication failed | Any other Firebase error (for example Email/Password sign-in is not enabled in the project) |

### Map screen

| Message | When it appears |
|---|---|
| Could not download data from Meteo.lt. Check your internet connection | The download failed or Meteo.lt answered with an error |
| Meteo.lt returned data that could not be read | The answer from Meteo.lt was not in the expected format |
| You must be signed in to load weather data | The session was rejected while loading a forecast |
| Something went wrong while loading the data. Try again | An unexpected error happened in the app |
| Loading forecast… | The forecast for the tapped place is downloading |
| No forecast is available for this place | Meteo.lt returned no forecast for the place |

---

## Languages

The app is available in **English** (default) and **Lithuanian**. It uses the language
of the phone: set the phone to *Lietuvių* (**Settings → System → Languages**) and the
app shows, for example, **Prisijungti** instead of *Sign in* and **Visos savivaldybės**
instead of *All divisions*. For any other language, the English texts are used.

The names of places and divisions come from Meteo.lt and are always in Lithuanian.

No text is written in the Java code or the layouts, so a new language can be added
without changing the code:

1. Create the folder `app/src/main/res/values-xx/`, where `xx` is the language code,
   for example `values-de` (German).
2. Copy `values/strings.xml` into it and translate the text between the tags. Don't
   change the `name="…"` attributes, and keep placeholders such as `%1$d` and `%1$.1f`.
3. `places_shown` is a plural: give every `quantity` your language needs (for example
   `one`, `few`, `many`, `other`).

Android Studio's **Translations Editor** (right-click `strings.xml` → *Open Translations
Editor*) shows all languages side by side and marks missing translations.

---

## Troubleshooting

| Problem | What to do |
|---|---|
| The build fails with *File google-services.json is missing* | Create the file as described in [Setting up Firebase](#setting-up-firebase-google-servicesjson) and put it in `app/` (not in the project root). |
| The build fails with *No matching client found for package name 'com.example.meteomap'* | The Android app in your Firebase project was registered with a different package name. Add an Android app with `com.example.meteomap` and download the file again. |
| **Authentication failed** when signing in or creating an account | Email/Password sign-in is probably not enabled: Firebase console → Authentication → Sign-in method → Email/Password → Enable. |
| **Wrong email or password** although the account exists | Check the spelling; the password is case-sensitive. Accounts belong to one Firebase project: an account created with another `google-services.json` does not exist in yours. |
| **No connection to the authentication service** | Check the internet connection of the phone or emulator. On the emulator, try a cold boot. |
| The map is grey or the tiles don't load | The map tiles need internet access. Wait a moment, or move the map; tiles that were loaded once are kept in the app's cache. |
| *Could not download data from Meteo.lt…* | Check the internet connection and tap **Retry**. If it keeps failing while the internet works, Meteo.lt may be unavailable or limiting requests; try again a minute later. |
| No dots on the map | Look at the counter: **0 of … places shown** means the filters match nothing. Choose **All divisions** and clear the search field. |
| You are sent back to the Sign in screen | Your session is no longer valid (for example the account was disabled or deleted). Sign in again or create a new account. |
| The app is in the wrong language | The app follows the phone's language; only English and Lithuanian are included. |

---

## For developers

### Project structure

```
MADT_Lab6_MeteoMap/
├── app/src/main/
│   ├── java/com/example/meteomap/
│   │   ├── MeteoMapApplication.java       osmdroid setup (user agent, tile cache)
│   │   ├── auth/
│   │   │   ├── LoginActivity.java         Sign in / Create account screen
│   │   │   ├── LoginInputValidator.java   email and password checks
│   │   │   ├── AuthErrorMessages.java     Firebase errors → string resources
│   │   │   └── FirebaseSessionProvider.java  verifies the Firebase session (ID token)
│   │   ├── data/
│   │   │   ├── MeteoRepository.java       Meteo.lt requests, only for signed-in users
│   │   │   ├── MeteoJsonParser.java       JSON → Place / ForecastEntry (org.json)
│   │   │   ├── HttpFetcher.java, HttpUrlConnectionFetcher.java  HTTP GET
│   │   │   ├── SessionProvider.java       "is a valid user signed in" interface
│   │   │   └── MeteoDataException.java, NotAuthenticatedException.java
│   │   ├── map/
│   │   │   ├── MapActivity.java           map, filters, forecast panel, menu
│   │   │   ├── MapViewModel.java          background downloads, LiveData state
│   │   │   ├── PlaceFilter.java           division + name filter (diacritic-insensitive)
│   │   │   ├── ForecastSelector.java      picks the forecast for the current hour
│   │   │   ├── ForecastFormatter.java     forecast → localized text
│   │   │   ├── WeatherConditions.java     condition codes → string resources
│   │   │   └── PlacesState.java, ForecastState.java  UI states
│   │   └── model/Place.java, model/ForecastEntry.java
│   ├── res/layout/                        activity_login, activity_map
│   ├── res/menu/menu_map.xml              Refresh, Sign out
│   ├── res/values/strings.xml             English texts
│   ├── res/values-lt/strings.xml          Lithuanian texts
│   └── AndroidManifest.xml
├── app/src/test/                          unit tests (JUnit)
├── app/google-services.json               your Firebase config (not in the repository)
├── docs/code-review.md                    code review with 12 findings
├── docs/repository-description.txt        the GitHub "About" text
└── build.gradle, settings.gradle, gradle/ Gradle build files (version catalog)
```

### Data source: Meteo.lt API

The data comes from the public [Meteo.lt API](https://api.meteo.lt/) of the Lithuanian
Hydrometeorological Service (LHMT). No API key is needed. The app uses two endpoints:

| Request | Used for |
|---|---|
| `GET https://api.meteo.lt/v1/places` | All forecast places: `code`, `name`, `administrativeDivision`, `coordinates.latitude` / `longitude`. Places without coordinates are skipped. |
| `GET https://api.meteo.lt/v1/places/{code}/forecasts/long-term` | Hourly forecast for one place: `forecastTimeUtc`, `airTemperature`, `feelsLikeTemperature`, `windSpeed`, `windGust`, `relativeHumidity`, `totalPrecipitation`, `conditionCode`. |

Meteo.lt allows about 180 requests per minute from one IP address. The data is
published under the CC BY-SA 4.0 licence; the source is LHMT.

### Background work

Downloads run on a 2-thread `ExecutorService` in `MapViewModel`, using
`HttpURLConnection` (timeouts, UTF-8, a `User-Agent` header). Results are posted to the
main thread and shown through `LiveData`, so the screen never freezes, and a rotation
keeps the data and filters. A forecast answer for a place that is no longer selected is
ignored. Unexpected errors are turned into an error message instead of crashing the app.

### Authentication: only signed-in users call the API

* `LoginActivity` uses Firebase Authentication (`createUserWithEmailAndPassword`,
  `signInWithEmailAndPassword`). `MapActivity` opens the Sign in screen when nobody is
  signed in.
* Before **every** Meteo.lt request, `MeteoRepository` calls
  `SessionProvider.verifySignedInUser()`. `FirebaseSessionProvider` asks Firebase for the
  user's ID token (`getIdToken(false)`, on the background thread, 15 s timeout): a valid
  cached token is used at once, an expired one is refreshed. If Firebase rejects the
  user (disabled, deleted, revoked), the user is signed out and no request is sent.

### Map: osmdroid

The map is [osmdroid](https://github.com/osmdroid/osmdroid) 6.1 with OpenStreetMap
(MAPNIK) tiles, so no Google Maps API key is needed. The places are drawn with a
`SimpleFastPointOverlay`, which stays fast with about 2 400 points. The tile cache is
in the app's cache folder, and the user agent is `com.example.meteomap/1.0`.

### Libraries

AppCompat, Material Components, AndroidX Lifecycle (ViewModel, LiveData) 2.6.2,
Firebase BoM 33.5.1 (`firebase-auth`), osmdroid-android 6.1.20; `org.json` and JUnit 4
for the unit tests. Android Gradle Plugin 8.6.1, Gradle 8.7, compileSdk/targetSdk 34,
minSdk 24, Java 8 source level.

### Tests

**Unit tests** (`app/src/test/`, plain JUnit on the computer, 25 tests):

* `MeteoJsonParserTest` (6): parsing places and forecasts, places without coordinates
  are skipped, a missing division or missing forecast values, timestamps read as UTC,
  invalid JSON
* `MeteoRepositoryTest` (5): requests go to the right URLs; **no request is sent** when
  nobody is signed in or the session check fails
* `PlaceFilterTest` (5): division filter, name search ignoring case and diacritics,
  both filters together, sorted divisions
* `ForecastSelectorTest` (4): choosing the forecast for the current hour
* `MapViewModelTest` (3): an unexpected error or a signed-out user gives an error state
  instead of a crash; a valid answer gives the loaded forecast
* `LoginInputValidatorTest` (2): email and password checks

Result: `./gradlew assembleDebug testDebugUnitTest` → **BUILD SUCCESSFUL, 25 tests,
0 failures** (see [docs/code-review.md](docs/code-review.md)).

**Not yet verified on a device or emulator:** signing in against a live Firebase
project, the map display and the forecast tap have not been tested at runtime.

### Code review

The code review is in [docs/code-review.md](docs/code-review.md): a checklist of the lab
requirements, 12 findings ranked by priority, and the two highest-priority changes that
were implemented:

1. the Firebase session is verified before each API request (finding 1);
2. unexpected errors in background downloads no longer crash the app or leave a
   progress indicator spinning (finding 2).

---

## Known limitations

From the code review ([docs/code-review.md](docs/code-review.md)); findings 1 and 2 are
fixed, these are still open:

* **Rotation while signing in (finding 3):** if you turn the phone while the sign-in
  request runs, you are signed in but the Sign in screen stays. Tap **Sign in** again,
  or reopen the app.
* **Rejected session during a forecast (finding 4):** the panel shows *"You must be
  signed in to load weather data"*, but you are not sent to the Sign in screen. Use
  **Sign out** and sign in again.
* **Error message for server errors (finding 5):** any error answer from Meteo.lt is
  shown as *"Check your internet connection"*, even when the internet works.
* **Selection highlight (finding 6):** the outline of the selected dot disappears when
  you change a filter or turn the phone; the panel can still show a place that the
  filter now hides.
* Smaller issues (findings 7–12): fast tapping downloads forecasts that are then
  ignored, an unused network-state permission, a hard-coded label colour, a password
  message that is not a plural, and dependency versions that are a few releases behind.

Other limitations of the design: the list of places is kept only in memory (it is
downloaded again after the app is closed), only the forecast for the current hour is
shown, and there is no offline mode.
