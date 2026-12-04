# MCO Assessment TMDB

[![Latest release](https://img.shields.io/github/v/release/aldyhermawan1/mco-assessment-tmdb?include_prereleases&sort=date&label=latest%20release)](https://github.com/aldyhermawan1/mco-assessment-tmdb/releases)
[![Android Release](https://github.com/aldyhermawan1/mco-assessment-tmdb/actions/workflows/android-release.yml/badge.svg?branch=develop)](https://github.com/aldyhermawan1/mco-assessment-tmdb/actions/workflows/android-release.yml)

A native Android app for browsing movies from [The Movie Database (TMDB)](https://www.themoviedb.org/) API.

Built with Kotlin and Jetpack Compose. It uses Clean Architecture (data → domain → presentation), MVI for the presentation layer and Koin for dependency injection.

## Getting started

### Requirements

- Android Studio with AGP 9.5 support
- JDK 17+
- Android SDK platform 37.1 (Gradle downloads it on the first build if it's missing)

### TMDB access token

The app calls TMDB with a v4 **API Read Access Token**. You can create one under
[TMDB → Settings → API](https://www.themoviedb.org/settings/api). Add it to `local.properties` in the project root. That file is gitignored, so the token is never committed:

```properties
TMDB_ACCESS_TOKEN=eyJhbGciOi...
```

The token ends up in `BuildConfig.TMDB_ACCESS_TOKEN` of the `:core` module. If it's missing, every request fails with HTTP 401 and the screen tells you the token is missing or invalid.

### Build and test

```bash
./gradlew assembleDebug        # build the debug APK
./gradlew testDebugUnitTest    # run unit tests
```

### Release signing

Release builds are signed when `local.properties` has the keystore entries. The keystore itself sits in `jks/`, which is gitignored:

```properties
RELEASE_STORE_FILE=jks/mco-assessment-tmdb-keystore
RELEASE_STORE_PASSWORD=...
RELEASE_KEY_ALIAS=...
RELEASE_KEY_PASSWORD=...
```

Without these entries `assembleRelease` still works, but the APK is unsigned.

## CI/CD

[`.github/workflows/android-release.yml`](.github/workflows/android-release.yml) runs on every push to `develop` (a merged PR or a direct push), and can also be started by hand from the Actions tab. It runs the unit tests, builds the signed release APK and the debug APK, and publishes both to a prerelease named `v1.0.<run number>-dev` on the Releases page.

No secret is committed. The workflow rebuilds `local.properties` and the keystore from two repository secrets (Settings → Secrets and variables → Actions):

| Secret | Value |
| --- | --- |
| `LOCAL_PROPERTIES` | The contents of your `local.properties` (`TMDB_ACCESS_TOKEN` and the `RELEASE_*` entries). The `sdk.dir` line is dropped on CI. |
| `RELEASE_KEYSTORE_BASE64` | The keystore, base64-encoded |

To copy the keystore as base64 on Windows:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("jks\mco-assessment-tmdb-keystore")) | Set-Clipboard
```

The workflow also needs **Settings → Actions → General → Workflow permissions → Read and write permissions** to create releases.

Note that the TMDB token still ships inside the APK. The secrets keep it out of the repository, not out of the app. At build time `core/build.gradle.kts` XORs the token with a key derived from it and stores both as byte arrays in `BuildConfig`, and `TokenDecoder` rebuilds it at runtime. That keeps the token from showing up as a plain string to `strings`, jadx, or scrapers searching APKs for `eyJ…`. It is light obfuscation, not protection: anyone determined can still recover it from the decoding code, from memory, or from the `Authorization` header. This is acceptable here because a TMDB read access token is read-only and can be regenerated in TMDB settings if it leaks. A production app would keep the token on a small backend proxy that forwards requests to TMDB, so it never reaches the device.

## Tech stack

| Area | Library |
| --- | --- |
| Language | Kotlin 2.5 |
| UI | Jetpack Compose, Material 3 |
| Architecture | Clean Architecture + MVI |
| DI | Koin |
| Networking | Retrofit 3, OkHttp 5, kotlinx.serialization |
| Paging | Paging 3 |
| Images | Coil 3 |
| HTTP inspector | Chucker (debug builds only) |
| Logging | Timber |
| Testing | JUnit 4, MockK, Turbine, kotlinx-coroutines-test |

All versions live in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Modules

```
MCOAssessmentTMDB
├── app     → the application: data, domain and presentation layers per feature
└── core    → shared foundation used by every feature (MVI base, state, errors, networking, paging)
```

`:app` depends on `:core`. `:core` knows nothing about any feature.

### `:core`

Package `com.hermaone.mcoassessmenttmdb.core`

| Package | What it holds |
| --- | --- |
| `base` | `BaseMviViewModel`, the MVI base for every ViewModel. Also `BaseRepository` and the `RemoteDataSource` / `LocalDataSource` markers |
| `state` | `ScreenState` (Default / Loading / Success / Error / Offline) and Compose renderers, including `LazyPagingItems.Render` and `renderAppend` for endless lists |
| `exceptions`, `error` | Typed exceptions the data layer throws: `ApiException`, `ConnectionLostException`, `TimeoutException`, `HostResolutionException`, `MalformedResponseException`, and so on |
| `extensions` | Helpers that are safe with coroutine cancellation (`suspendRunCatching`, `isCancellation`) |
| `pagination` | `paginatedFlow` and `StrategyPagingSource`, a Paging 3 source driven by a key strategy. `PageStrategy` handles TMDB's page-number paging |
| `network` | OkHttp/Retrofit setup, interceptors, `safeApiCall`, `PagedResponse<T>`, `TmdbImage` URL builder |
| `di` | Koin modules: `coreModule` (dispatchers, `Json`) and `networkModule` (OkHttp, Retrofit) |
| `utils` | `AppJson`, the single app-wide `Json` configuration |

#### Networking

Interceptors run in this order, outermost first:

1. **`ConnectivityInterceptor`** quietly retries GET requests after brief connection drops. If there's no internet, the failure becomes a `ConnectionLostException`, which the screen shows as an offline state.
2. **`NonJsonResponseInterceptor`** turns a non-JSON success response (for example a captive portal page) into a clear error, instead of a confusing parse failure.
3. **`AuthInterceptor`** adds `Authorization: Bearer <TMDB_ACCESS_TOKEN>`.
4. **`ChuckerInterceptor`** records HTTP traffic so you can inspect it in a notification while debugging. The `Authorization` header is redacted. Release builds use the no-op artifact.
5. **`HttpLoggingInterceptor`** logs request and response bodies to Logcat in debug builds.

`safeApiCall { api.call() }` wraps every Retrofit call. It returns the body, or throws one of the typed exceptions from `core.exceptions`. It also reads TMDB's error body (`status_code`, `status_message`). Because of this, no layer above the data sources ever sees a Retrofit, OkHttp or IO type.

## Architecture

```
┌──────────────────────────── presentation ────────────────────────────┐
│  Screen (Compose) ──Intent──▶ ViewModel ──Event──▶ reduce() ──▶ State │
│        ▲                         │                                   │
│        └──────── State / Effect ─┘                                   │
└───────────────────────────────────┬──────────────────────────────────┘
                                    │ calls
┌───────────────────────────── domain ─────────────────────────────────┐
│  UseCase ──▶ Repository (interface) ──▶ domain models                │
└───────────────────────────────────┬──────────────────────────────────┘
                                    │ implemented by
┌────────────────────────────── data ──────────────────────────────────┐
│  RepositoryImpl ──▶ RemoteDataSource ──▶ ApiClient (Retrofit)        │
│        └── mapper: Response DTO ──▶ domain model                      │
└──────────────────────────────────────────────────────────────────────┘
```

**Dependency rule:** presentation → domain ← data. The domain layer is plain Kotlin and depends on neither of the other two. The data layer implements the domain's repository interfaces.

### Feature layout in `:app`

Each feature follows the same package structure. The `movie` feature is the reference example:

```
com.hermaone.mcoassessmenttmdb
├── data/movie
│   ├── remote/            MovieApiClient (Retrofit), MovieRemoteDataSource + Impl
│   ├── model/response/    MovieItemResponse (@Serializable DTOs)
│   ├── mapper/            MovieItemResponse.toDomain()
│   └── MovieRepositoryImpl.kt
├── domain/movie
│   ├── model/             Movie
│   ├── usecase/           GetDiscoverMoviesUseCase + Impl
│   └── MovieRepository.kt
├── presentation
│   ├── common/            shared views (loading / error / retry) and error-to-message mapping
│   └── discover/          DiscoverMovieContract, DiscoverMovieViewModel, DiscoverMovieScreen, components/
├── di/                    MovieModule, AppModules (the list Koin starts with)
└── MCOApplication.kt      starts Koin and Timber
```

### Data layer

- **ApiClient** is a Retrofit interface that returns `Response<T>`.
- **RemoteDataSource** wraps each call in `safeApiCall` and returns DTOs.
- **RepositoryImpl** maps DTOs to domain models. For paged endpoints it builds a `Flow<PagingData<T>>` with `paginatedFlow(PageStrategy(), ...)` and uses `PagedResponse.isLastPage` to stop paging.

### Domain layer

- **Models** are plain data classes, already shaped for the UI. For example, `posterUrl` is a full URL and `releaseYear` is extracted from the date.
- **Repository interfaces** extend `BaseRepository`.
- **Use cases** each expose one `operator fun invoke(...)` behind an interface, so ViewModels can be tested with a fake.

### Presentation layer: MVI

Every screen has a **Contract** with four types and a ViewModel that extends `BaseMviViewModel<Intent, Event, State, Effect>`:

| Type | Role | Example (`discover`) |
| --- | --- | --- |
| **Intent** | What the user did, sent by the UI through `onIntent()` | `SelectGenre`, `Refresh`, `ClickMovie` |
| **Event** | What happened as a result. It's the only input to `reduce()` | `GenreChanged`, `RefreshRequested` |
| **State** | An immutable snapshot the UI renders. Only `reduce()` changes it | `DiscoverMovieState(genreId, genreName, refreshSignal)` |
| **Effect** | A one-off action the UI consumes once | `NavigateToDetail(movieId)` |

Flow: `UI ─Intent→ onIntent() ─sendEvent→ reduce(state, event) → new State → UI`. One-off actions go through `sendEffect()` → `effect` flow → the UI collects it in a `LaunchedEffect`.

Paged lists live in a separate `Flow<PagingData<T>>` on the ViewModel. It's derived from `state` with `flatMapLatest` and `cachedIn(viewModelScope)`, so changing the genre or requesting a refresh in the state starts a new pager automatically.

Each screen is split in two:

- **`XxxRoute`** is stateful. It gets the ViewModel with `koinViewModel()`, collects `state`, `effect` and paged items, and handles navigation callbacks.
- **`XxxScreen`** is stateless. It takes `state`, items and `onIntent: (Intent) -> Unit`, so it's easy to preview and test.

### Dependency injection

Koin modules are listed in [`AppModules.kt`](app/src/main/java/com/hermaone/mcoassessmenttmdb/di/AppModules.kt) and started in `TMDBApplication`:

```kotlin
val movieModule = module {
    single<MovieApiClient> { get<Retrofit>().create(MovieApiClient::class.java) }
    singleOf(::MovieRemoteDataSourceImpl) { bind<MovieRemoteDataSource>() }
    singleOf(::MovieRepositoryImpl) { bind<MovieRepository>() }
    factoryOf(::GetDiscoverMoviesUseCaseImpl) { bind<GetDiscoverMoviesUseCase>() }
    viewModelOf(::DiscoverMovieViewModel)
}
```

### Error handling

1. `safeApiCall` turns failures into typed exceptions from `core.exceptions`.
2. Paging surfaces them as `LoadState.Error`. Non-paged calls surface them through `startMviSuspend` / `startMviFlow` → `onError`.
3. The UI maps each exception to a message with `Throwable.toUserMessage()` (`presentation/common/ErrorMessage.kt`). It offers a retry: `items.retry()` for paged lists, or an Intent otherwise.

## Adding a new feature

1. **Data**: add the DTOs, a Retrofit `XxxApiClient`, `XxxRemoteDataSource` + Impl (using `safeApiCall`), and a mapper.
2. **Domain**: add the domain model, a `XxxRepository` interface, and `XxxUseCase` + Impl.
3. **Data**: implement `XxxRepositoryImpl`. Use `paginatedFlow` for endless lists.
4. **Presentation**: add `XxxContract` (Intent / Event / State / Effect), `XxxViewModel : BaseMviViewModel`, and `XxxRoute` + `XxxScreen`.
5. **DI**: add a Koin `xxxModule` and register it in `appModules`.
6. **Tests**: cover the success and failure cases of the ViewModel and data source.

## Testing

Unit tests live in each module's `src/test`:

- `core`: [`SafeApiCallTest`](core/src/test/java/com/hermaone/mcoassessmenttmdb/core/network/utils/SafeApiCallTest.kt) checks that a successful body is returned, and that TMDB error bodies, unknown hosts and timeouts become the right typed exceptions.
- `app`: [`DiscoverMovieViewModelTest`](app/src/test/java/com/hermaone/mcoassessmenttmdb/presentation/discover/DiscoverMovieViewModelTest.kt) checks that each Intent produces the expected State change or Effect, using MockK and Turbine.
