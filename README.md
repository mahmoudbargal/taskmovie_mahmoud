# Kotlin Multiplatform Movie App

This project is a small Kotlin Multiplatform movie catalog application. It contains:

- A Ktor backend that exposes a fixed movie list as JSON.
- A shared Kotlin Multiplatform app module used by Android and iOS.
- A clean architecture client implementation with data source, repository, use case, ViewModel, and Compose UI layers.
- A single shared Compose Multiplatform screen that loads the list from the backend and renders loading, error, empty, and success states.

## What The App Does

The app starts on one screen called **Movie Catalog**. On launch, the shared `MoviesViewModel` calls `GetMoviesUseCase`, which asks the repository for movies. The repository loads the fixed list from the Ktor API through a Ktor HTTP client, maps API DTOs into domain models, and exposes the result to the UI.

The backend runs locally on port `8080` and exposes:

```text
GET /
GET /movies
```

`GET /movies` returns a JSON array of movies.

## Tech Stack

- Kotlin Multiplatform
- Compose Multiplatform
- Android application module
- iOS SwiftUI host with a shared Compose `UIViewController`
- Ktor Server with Netty
- Ktor Client for Android and iOS
- Coil 3 for Compose Multiplatform image loading
- Kotlinx Serialization
- Kotlin Coroutines and `StateFlow`
- JetBrains/AndroidX Lifecycle ViewModel for shared MVVM state
- Gradle Version Catalog

## Modules

```text
Task
|-- app
|   |-- androidApp   Android app entry point
|   |-- iosApp       iOS app entry point
|   `-- shared       Shared KMP client app code and Compose UI
|-- core             Shared API contract used by server and app
`-- server           Ktor backend
```

### `core`

The `core` module contains the shared network contract:

```text
core/src/commonMain/kotlin/com/mahmoud/task/core/model/MovieDto.kt
```

`MovieDto` is marked with `@Serializable`, so both the Ktor server and the KMP client use the same schema. This avoids duplicating API fields between backend and mobile.

### `server`

The `server` module is a JVM Ktor application.

Important files:

```text
server/src/main/kotlin/com/mahmoud/task/Application.kt
server/src/main/kotlin/com/mahmoud/task/movies/MovieCatalog.kt
server/src/test/kotlin/com/mahmoud/task/ApplicationTest.kt
```

Responsibilities:

- Starts a Netty server on `0.0.0.0:8080`.
- Installs Ktor `ContentNegotiation` with Kotlinx JSON.
- Serves a fixed in-memory movie catalog from `GET /movies`.
- Includes server tests that verify the root endpoint and movie catalog endpoint.

### `app:shared`

The `app:shared` module contains the app feature. It is organized around clean architecture:

```text
app/shared/src/commonMain/kotlin/com/mahmoud/task
|-- data
|   |-- remote
|   |   |-- HttpClientFactory.kt
|   |   |-- KtorMovieRemoteDataSource.kt
|   |   `-- MovieRemoteDataSource.kt
|   `-- repository
|       |-- MovieMapper.kt
|       `-- MovieRepositoryImpl.kt
|-- di
|   `-- MovieFeatureFactory.kt
|-- domain
|   |-- model
|   |   `-- Movie.kt
|   |-- repository
|   |   `-- MovieRepository.kt
|   `-- usecase
|       `-- GetMoviesUseCase.kt
|-- platform
|   `-- AppConfig.kt
|-- presentation
|   `-- movies
|       |-- MoviesUiState.kt
|       `-- MoviesViewModel.kt
`-- App.kt
```

## Architecture

The app follows this flow:

```mermaid
flowchart LR
    UI["Compose UI\nApp.kt"] --> VM["MoviesViewModel"]
    VM --> UC["GetMoviesUseCase"]
    UC --> REPO["MovieRepository"]
    REPO --> DS["MovieRemoteDataSource"]
    DS --> API["Ktor API\nGET /movies"]
```

### Presentation Layer

`MoviesViewModel` owns screen state through `StateFlow<MoviesUiState>`.

It exposes:

- `uiState`: current screen state.
- `loadMovies()`: fetch or retry action.

The UI observes state with `collectAsStateWithLifecycle()` and renders:

- Loading indicator.
- Error panel with retry.
- Empty state with retry.
- Movie list.

### Domain Layer

The domain layer contains business-facing models and contracts:

- `Movie`
- `MovieRepository`
- `GetMoviesUseCase`

The domain layer does not know about Ktor, JSON, DTOs, Android, iOS, or Compose.

### Data Layer

The data layer contains implementation details:

- `KtorMovieRemoteDataSource` performs the network call.
- `MovieRepositoryImpl` maps DTOs into domain models.
- `HttpClientFactory` configures the shared Ktor client and JSON parser.

### Platform Layer

Android and iOS need different local server URLs:

```text
Android emulator:       http://10.0.2.2:8080
Android physical device: http://192.168.234.127:8080
iOS simulator:          http://127.0.0.1:8080
iOS physical device:    http://192.168.234.127:8080
```

Those values are provided through Kotlin `expect/actual` declarations. The app keeps more than one candidate URL and tries the best platform-specific address first, with the LAN address as a fallback.

```text
app/shared/src/commonMain/kotlin/com/mahmoud/task/platform/AppConfig.kt
app/shared/src/androidMain/kotlin/com/mahmoud/task/platform/AppConfig.android.kt
app/shared/src/iosMain/kotlin/com/mahmoud/task/platform/AppConfig.ios.kt
```

## API Contract

`GET /movies`

Example response:

```json
[
  {
    "id": 1,
    "title": "The Grand Budapest Hotel",
    "releaseYear": 2014,
    "genre": "Adventure Comedy",
    "rating": 8.1,
    "runtimeMinutes": 99,
    "posterUrl": "https://image.tmdb.org/t/p/w500/eWdyYQreja6JGCzqHWXpWHDrrPo.jpg",
    "overview": "A concierge and his lobby boy become tangled in a theft, a family fortune, and a changing Europe."
  }
]
```

The UI loads each `posterUrl` with Coil 3. If the poster is still loading or cannot be fetched, the card keeps a local initials fallback in the same poster frame.

## Running The Project

### 1. Start The Backend

From the project root:

```bash
./gradlew :server:run
```

The server runs at:

```text
http://localhost:8080
```

Check the API manually:

```bash
curl http://localhost:8080/movies
```

### 2. Run Android

Start the Ktor server first, then run the Android app from Android Studio or build it with:

```bash
./gradlew :app:androidApp:assembleDebug
```

The Android emulator cannot call your machine with `localhost`, so the app prefers:

```text
http://10.0.2.2:8080
```

On a physical Android device, the app prefers your Mac LAN address:

```text
http://192.168.234.127:8080
```

The Android manifest includes:

- `android.permission.INTERNET`
- `android:usesCleartextTraffic="true"`

This is for local development against the HTTP backend.

### 3. Run iOS

Start the Ktor server first, then open:

```text
app/iosApp
```

Run the `iosApp` scheme in Xcode.

The iOS simulator prefers:

```text
http://127.0.0.1:8080
```

On a physical iOS device, the app can fall back to:

```text
http://192.168.234.127:8080
```

`Info.plist` enables local networking through `NSAllowsLocalNetworking`, adds a local-network usage description, and allows local HTTP exceptions for development.

## Testing And Verification

Run server tests:

```bash
./gradlew :server:test
```

Compile the shared Android target:

```bash
./gradlew :app:shared:compileAndroidMain
```

Run shared Android host tests:

```bash
./gradlew :app:shared:testAndroidHostTest
```

Run iOS simulator tests:

```bash
./gradlew :app:shared:iosSimulatorArm64Test
```

## Network Logs

The shared Ktor client installs the `Logging` plugin with `LogLevel.ALL`, so the app prints request URLs, headers, response status, response headers, and response body for movie API calls.

The remote data source also prints fallback attempts:

```text
MovieApi: GET http://10.0.2.2:8080/movies
MovieApi: SUCCESS http://10.0.2.2:8080/movies (5 movies)
```

On Android, check Logcat for `MovieApi` or `ktor`. On iOS, check the Xcode console.

The main verification command used during development was:

```bash
./gradlew :server:test :app:shared:compileAndroidMain
```

## Notes For Reviewers

- The app is intentionally one screen, as requested.
- The movie list is fixed and served by the backend, not hardcoded in the mobile UI.
- The shared client app uses Ktor for network calls on both Android and iOS.
- The architecture is split into data, domain, presentation, and a tiny dependency factory.
- The `core` module owns the shared API DTO so the backend and app stay aligned.
- The project uses local HTTP for easy demo setup. For production, use HTTPS and remove broad cleartext settings.

## Common Issues

### The app shows an error state

Make sure the backend is running:

```bash
./gradlew :server:run
```

Then retry in the app.

### Android cannot reach the backend

The Android emulator reaches the host machine through:

```text
10.0.2.2
```

For a physical device, make sure the phone and Mac are on the same network and that the server is bound to `0.0.0.0`. The current physical-device fallback is:

```text
192.168.234.127
```

### iOS cannot reach the backend

Make sure the server is running on the same Mac as the simulator. The iOS simulator should reach it through:

```text
127.0.0.1
```

For a physical iOS device, make sure the device and Mac are on the same network and accept the local-network permission prompt.
