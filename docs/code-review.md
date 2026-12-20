# Code review: MADT Lab #6 Meteo Map (Firebase + Meteo.lt + osmdroid)

Scope: every class in `app/src/main/java/com/example/meteomap/`, the layouts, menu,
`strings.xml` (English and Lithuanian), `AndroidManifest.xml`, the Gradle files and the JVM
unit tests in `app/src/test/`.

Review order: the lab's special requirements first (authentication gate, external auth
service, coordinates on a map, filtering, localizable text), then correctness, threading
and lifecycle, error handling and security, then smaller quality issues. Line numbers refer
to the code **before** the two fixes below were applied.

## Lab requirements checklist

| Requirement | Status |
|---|---|
| Only authenticated users may send requests to the API | Met, but weakly: `MeteoRepository` refuses every request when `FirebaseAuth.getCurrentUser()` is null. The check trusts the locally cached user and never confirms the session with Firebase (finding 1). |
| Authentication through an external service (Firebase) | Met: Firebase Email/Password sign in and account creation in `LoginActivity` |
| API with geographic coordinates | Met: Meteo.lt `/v1/places` (latitude/longitude) and `/v1/places/{code}/forecasts/long-term` |
| Data shown on a map for authenticated users | Met: osmdroid `MapView` with a `SimpleFastPointOverlay` of about 1800 places. `MapActivity` sends signed-out users back to the login screen. |
| Filtering of large data sets | Met: division dropdown plus a name search that ignores case and diacritics (`PlaceFilter`) |
| Downloads in the background (async processing) | Met: `ExecutorService` in `MapViewModel`, results posted to the main thread and published through LiveData |
| All displayed text is localizable | Met: all UI text is in `values/strings.xml`, with a Lithuanian `values-lt/strings.xml`. Weather condition codes and Firebase errors are mapped to string resources. |
| Meaningful names, Java coding standards | Met: clear package split (`auth`, `data`, `map`, `model`), immutable models, small classes |

## Findings

| # | Priority | Where | Problem | Impact | Suggested fix | Done |
|---|---|---|---|---|---|---|
| 1 | **High** | `auth/FirebaseSessionProvider.java:20-22`, `data/MeteoRepository.java:52-56` | The gate behind the lab's first special requirement only checks `firebaseAuth.getCurrentUser() != null`. That object is cached on the device. It is never checked against Firebase, and this app never asks for an ID token, so the token is never refreshed. | A user whose account is disabled or deleted in the Firebase console, or whose sessions are revoked, stays "authenticated" and keeps calling the API with no time limit. The requirement is met only on paper. | Before each request, ask Firebase for the user's ID token (`getIdToken(false)`, blocking on the worker thread). A valid cached token comes back at once, and an expired one is refreshed, which fails for rejected accounts. On an auth failure, sign the user out and throw `NotAuthenticatedException`. A connection problem becomes an `IOException`. | **Implemented** |
| 2 | **High** | `map/MapViewModel.java:143-166` (`selectPlace`), `map/MapViewModel.java:176-188` (`loadPlaces`) | The background tasks catch only the three checked exceptions. Any `RuntimeException` (a parsing edge case such as a value of an unexpected type, a library bug, an `IllegalStateException`) escapes the `Runnable`. | On Android, an uncaught exception on an executor thread crashes the whole app. If it did not, the places progress bar or the "Loading forecast…" text would stay forever, because no result is ever posted. | Catch `RuntimeException` at the task boundary, log it, and post an error state with a new localized message (`error_unexpected`) so that Retry works. Move the forecast logic into a static method that can be unit-tested. | **Implemented** |
| 3 | Medium | `auth/LoginActivity.java:76` | `addOnCompleteListener(this, …)` is removed when the activity stops. If the screen rotates while signing in, the new activity never gets the result. Firebase still signs the user in, but the login form stays on screen with its buttons enabled. | Confusing UI: the user is signed in but stuck on the login screen until they tap Sign in again. | Register a `FirebaseAuth.AuthStateListener` in `onStart`/`onStop` that opens the map when a user appears, or keep the auth task in a ViewModel. |  |
| 4 | Medium | `map/MapViewModel.java:152`, `map/MapActivity.java:350-353` | When the session is rejected during a **forecast** request, only an error text is shown in the details card. A rejected **places** request, by contrast, returns to the login screen (`PlacesState.NOT_AUTHENTICATED`). | The two paths behave differently: the user stays on a map that can no longer load anything. | Add a `NOT_AUTHENTICATED` forecast status (or a shared "session ended" event) and send the user to `LoginActivity`. |  |
| 5 | Medium | `data/HttpUrlConnectionFetcher.java:39-41`, `map/MapViewModel.java:154,183` | Every non-200 response (404 for an unknown place, 429 rate limit, 5xx) becomes an `IOException`. It is then shown as "Check your internet connection". | A misleading message when the device is online but Meteo.lt refuses or fails the request. | Throw a dedicated `HttpStatusException` carrying the code, and map it to separate strings, e.g. "Meteo.lt is not available right now". |  |
| 6 | Low | `map/MapActivity.java:246-253` | The point overlay is rebuilt on every filter change, so the selected-point highlight is lost. The details card can keep showing a place that the filter now hides. A rotation also loses the highlight. | Minor UI inconsistency. | After rebuilding the overlay, select the point again from `viewModel`'s selected place, or clear the selection when that place is filtered out. |  |
| 7 | Low | `map/MapViewModel.java:143` | Every tap queues a new forecast download on the 2-thread pool. Answers for places that are no longer selected are ignored, but they are still downloaded. | Wasted requests when the user taps quickly, counting toward the Meteo.lt limit (180 requests per minute). | Keep the `Future` of the last forecast task and `cancel(true)` it when a new place is selected. |  |
| 8 | Low | `AndroidManifest.xml:6` | `ACCESS_NETWORK_STATE` is declared but never used. | An unneeded permission. | Either check connectivity before downloading (and show an "offline" message), or remove the permission. |  |
| 9 | Low | `map/MapActivity.java:281` | The label colour is hard-coded with `Color.BLACK`, while the point colours come from `colors.xml`. | Inconsistent with the rest of the styling, and it cannot be themed. | Add a `place_label` colour resource. |  |
| 10 | Low | `values/strings.xml:15` (`error_password_too_short`) | The message contains a count but is a plain string (lint `PluralsCandidate`). | Grammatically wrong in languages with plural forms, such as Lithuanian. | Turn it into a `<plurals>` resource. |  |
| 11 | Low | `app/google-services.json` | The Firebase config, with its API key, is part of the project that will be pushed to a public GitHub repository. Firebase keys are not secret, but they can be misused if they are not restricted. | Low risk. | Restrict the key to the Android package and SHA-1 in the Google Cloud console, or keep the file out of the public repository. |  |
| 12 | Low | `gradle/libs.versions.toml` | Several dependencies are a few versions behind (lint warnings). They were deliberately kept to match compileSdk 34 and Lab 5. | No functional impact. | Update together with compileSdk in a later iteration. |  |

## The two changes that were implemented

### Change 1: The session is verified with Firebase before each API request (finding 1)

* `data/SessionProvider`: `boolean isUserSignedIn()` was replaced by
  `void verifySignedInUser() throws NotAuthenticatedException, IOException`. It is marked
  `@WorkerThread` because it may contact Firebase.
* `auth/FirebaseSessionProvider`: if there is no current user, it throws
  `NotAuthenticatedException`. Otherwise it waits up to 15 s for `user.getIdToken(false)`
  (`Tasks.await`). The cached token is returned without network traffic while it is valid
  (up to 1 hour). An expired token is refreshed with Firebase, and the refresh fails for
  disabled or deleted users or revoked sessions.
  * A `FirebaseAuthException` signs the user out and throws `NotAuthenticatedException`.
    `MapActivity` already sends the user to the login screen when the places request
    reports this.
  * Network errors, timeouts and interruptions become `IOException`, which shows the
    existing network error with Retry.
* `data/MeteoRepository.requireSignedInUser()` now calls `verifySignedInUser()`, so the
  Meteo.lt URL is never fetched unless the check passes.
* Tests (`MeteoRepositoryTest`): the existing four tests now use the new interface. A new
  test, `loadPlaces_whenSessionCannotBeVerified_doesNotCallApi`, confirms that no API call
  is made when the session check fails.

### Change 2: Unexpected errors in background tasks no longer crash the app (finding 2)

* `map/MapViewModel.loadPlaces()`: a new `catch (RuntimeException e)` logs the error and
  posts `PlacesState.error(R.string.error_unexpected)`. The error panel with Retry then
  appears, instead of a crash or a progress bar that never stops.
* `map/MapViewModel.selectPlace()`: the download and the mapping of errors to states moved
  into `static ForecastState loadForecastState(repository, place, nowUtcMillis)`. This
  method never throws: a `RuntimeException` becomes
  `ForecastState.error(place, R.string.error_unexpected)`. The task posts whatever state
  it returns, and stale answers are still ignored.
* New string `error_unexpected` in `values/strings.xml` ("Something went wrong while
  loading the data. Try again") and in `values-lt/strings.xml` ("Įkeliant duomenis įvyko
  netikėta klaida. Bandykite dar kartą").
* `app/build.gradle`: `testOptions { unitTests.returnDefaultValues = true }`, so the
  `android.util.Log` call can run in the JVM unit tests.
* Tests (new `MapViewModelTest`):
  * `loadForecastState_runtimeError_returnsErrorStateInsteadOfThrowing`
  * `loadForecastState_signedOut_returnsNotSignedInError`
  * `loadForecastState_validResponse_returnsLoadedState`

## Build and test results

`gradlew assembleDebug testDebugUnitTest`: **BUILD SUCCESSFUL**. 25 unit tests, 0 failures,
0 errors (before the review there were 21):

| Test class | Tests |
|---|---|
| `LoginInputValidatorTest` | 2 |
| `MeteoJsonParserTest` | 6 |
| `MeteoRepositoryTest` | 5 |
| `ForecastSelectorTest` | 4 |
| `MapViewModelTest` | 3 |
| `PlaceFilterTest` | 5 |

The only compiler output was the usual Java 8 source/target deprecation warnings.

Not verified: the app was not run on an emulator or device. Signing in, the token check
against the live Firebase project, map rendering and the forecast tap have not been tested
at runtime.
