# MCO Assessment TMDB

[![Latest release](https://img.shields.io/github/v/release/aldyhermawan1/mco-assessment-tmdb?include_prereleases&sort=date&label=latest%20release)](https://github.com/aldyhermawan1/mco-assessment-tmdb/releases)
[![Android Release](https://github.com/aldyhermawan1/mco-assessment-tmdb/actions/workflows/android-release.yml/badge.svg?branch=develop)](https://github.com/aldyhermawan1/mco-assessment-tmdb/actions/workflows/android-release.yml)

A native Android app for browsing movies and TV shows with [The Movie Database (TMDB)](https://www.themoviedb.org/) API.

Built with Kotlin and Jetpack Compose. It uses Clean Architecture (data → domain → presentation), MVI for the presentation layer and Koin for dependency injection.

**[Download the latest APK](https://github.com/aldyhermawan1/mco-assessment-tmdb/releases/latest)** (take the `-release.apk` file)

## Screenshots

<table>
<tr>
<td align="center"><img src="docs/screenshots/home.png" width="200" alt="Home screen"><br>Home</td>
<td align="center"><img src="docs/screenshots/list.png" width="200" alt="List screen"><br>List</td>
<td align="center"><img src="docs/screenshots/search.png" width="200" alt="Search screen"><br>Search</td>
<td align="center"><img src="docs/screenshots/detail.png" width="200" alt="Detail screen"><br>Detail</td>
</tr>
</table>

## Features

| Screen | What it does |
| --- | --- |
| **Splash** | Branded intro with the TMDB attribution |
| **Home** | Movies and TV tabs, each with genres and Trending, Top rated and Upcoming rails. Pull to refresh. Every part loads and fails on its own |
| **Search** | Searches by title as you type (3 characters minimum, debounced), with endless results |
| **List** | Every page of a Home section or of one genre, as a grid or as rows |
| **Detail** | Trailer played inline (YouTube), overview, genres, facts and the first reviews |
| **Reviews** | Every review of a title, with long ones expandable |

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

[`.github/workflows/android-release.yml`](.github/workflows/android-release.yml) runs on every push to `develop` (a merged PR or a direct push), and can also be started by hand from the Actions tab. It runs the unit tests, builds the signed release APK and the debug APK, and publishes both to a release named `v1.0.<run number>` on the Releases page.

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
| Navigation | Navigation 3 |
| Images | Coil 3 |
| Video | android-youtube-player |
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
| `pagination` | `tmdbPagedFlow` for TMDB's paged endpoints, built on `paginatedFlow` and `StrategyPagingSource`, a Paging 3 source driven by a key strategy |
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

**Dependency rule:** presentation → domain ← data. The domain layer depends on neither of the other two. The data layer implements the domain's repository interfaces.

The domain is plain Kotlin with one deliberate exception: paged repositories and use cases return Paging 3's `Flow<PagingData<T>>`. Wrapping it in an own type would mean rebuilding what Paging already does (load states, retry, caching) for little gain.

### Layout of `:app`

Packages are split by layer first, then by feature:

```
com.hermaone.mcoassessmenttmdb
├── data
│   ├── media/             MediaApiClient (Retrofit), MediaRemoteDataSource + Impl, DTOs, mapper, GenreCache
│   └── detail, home, list, reviews, search      one RepositoryImpl each (detail also has its DTOs and mapper)
├── domain
│   ├── media/             shared models (MediaItem, Genre, MediaType, HomeSection), genre use cases
│   └── detail, home, list, reviews, search      repository interface and use cases
├── presentation
│   ├── common/            cards, rows, skeletons, top bar, error and paging views
│   └── detail, home, list, reviews, search, splash      Contract, ViewModel, Screen, Navigation, components/
├── navigation/            AppNavKey destinations and back stack helpers
├── di/                    one Koin module per feature, and AppModules (the list Koin starts with)
├── ui/theme/              TMDB colours, typography, light and dark schemes
├── App.kt                 the NavDisplay that hosts every screen
└── TMDBApplication.kt     starts Koin and Timber
```

All screens read the same TMDB movie and TV endpoints, so they share one API client and remote data source (`data/media`). Each feature keeps its own repository and use cases on top of it.

### Data layer

- **ApiClient** is a Retrofit interface that returns `Response<T>`.
- **RemoteDataSource** wraps each call in `safeApiCall` and returns DTOs.
- **RepositoryImpl** maps DTOs to domain models. For paged endpoints it builds a `Flow<PagingData<T>>` with `tmdbPagedFlow(fetch, mapper)`, which stops at the last page or TMDB's page 500 cap.
- **GenreCache** keeps the genres Home loaded, so other screens skip the call.

### Domain layer

- **Models** are plain data classes, already shaped for the UI. For example, `posterUrl` is a full URL, and fields TMDB leaves empty are null.
- **Repository interfaces** extend `BaseRepository`.
- **Use cases** each expose one `operator fun invoke(...)` behind an interface, so ViewModels can be tested with a fake.

### Presentation layer: MVI

Every screen has a **Contract** with four types and a ViewModel that extends `BaseMviViewModel<Intent, Event, State, Effect>`:

| Type | Role | Example (`search`) |
| --- | --- | --- |
| **Intent** | What the user did, sent by the UI through `onIntent()` | `ChangeQuery`, `SubmitQuery`, `ClickItem` |
| **Event** | What happened as a result. It's the only input to `reduce()` | `QueryChanged`, `QuerySettled` |
| **State** | An immutable snapshot the UI renders. Only `reduce()` changes it | `SearchState(mediaType, query, searchedQuery)` |
| **Effect** | A one-off action the UI consumes once | `NavigateToDetail(mediaType, id)` |

Flow: `UI ─Intent→ onIntent() ─sendEvent→ reduce(state, event) → new State → UI`. One-off actions go through `sendEffect()` → `effect` flow → the UI collects it in a `LaunchedEffect`.

Paged lists live in a separate `Flow<PagingData<T>>` on the ViewModel. It's derived from `state` with `flatMapLatest` and `cachedIn(viewModelScope)`, so a new settled search query starts a new pager automatically. Screens whose input never changes (List, Reviews) create their pager once.

Each screen is split in two:

- **`XxxRoute`** is stateful. It gets the ViewModel with `koinViewModel()`, collects `state`, `effect` and paged items, and handles navigation callbacks.
- **`XxxScreen`** is stateless. It takes `state`, items and `onIntent: (Intent) -> Unit`, so it's easy to preview and test.

### Navigation

Navigation 3 with a serializable back stack, so it survives process death. Each destination is an `AppNavKey` in `navigation/AppNavKey.kt`, and each screen registers itself with an `xxxNavigation(backStack)` function called from `App.kt`. Screens never touch the back stack: they send an Effect, and the Route turns it into a callback.

### Dependency injection

Koin modules are listed in [`AppModules.kt`](app/src/main/java/com/hermaone/mcoassessmenttmdb/di/AppModules.kt) and started in `TMDBApplication`:

```kotlin
val searchModule = module {
    // Data
    singleOf(::SearchRepositoryImpl) { bind<SearchRepository>() }

    // Domain
    factoryOf(::SearchMediaUseCaseImpl) { bind<SearchMediaUseCase>() }

    // Presentation. The media type comes from the destination, through parametersOf
    viewModelOf(::SearchViewModel)
}
```

`MediaApiClient`, the remote data source and genres are provided once by `mediaModule`.

### Error handling

1. `safeApiCall` turns failures into typed exceptions from `core.exceptions`.
2. Paging surfaces them as `LoadState.Error`. Non-paged calls surface them through `startMviSuspend` / `startMviFlow` → `onError`.
3. The UI maps each exception to a full-screen state with `Throwable.toScreenError()` (`presentation/common/ScreenError.kt`), or to a message with `toUserMessage()` for a failed next page. Screens with several parts show a failed part inline and keep the rest. A rejected token has no retry; everything else does: `items.retry()` for paged lists, or an Intent otherwise.

## Adding a new feature

1. **Data**: add any new endpoint to `MediaApiClient` and `MediaRemoteDataSource` (using `safeApiCall`), with its DTOs and mapper.
2. **Domain**: add the domain model, a `XxxRepository` interface, and `XxxUseCase` + Impl.
3. **Data**: implement `XxxRepositoryImpl`. Use `tmdbPagedFlow` for endless lists.
4. **Presentation**: add `XxxContract` (Intent / Event / State / Effect), `XxxViewModel : BaseMviViewModel`, `XxxRoute` + `XxxScreen` and `xxxNavigation`.
5. **Navigation**: add an `AppNavKey` destination and register `xxxNavigation` in `App.kt`.
6. **DI**: add a Koin `xxxModule` and register it in `appModules`.
7. **Tests**: cover the success and failure cases.

## Testing

Unit tests live in each module's `src/test` (JUnit 4, MockK, Turbine, coroutines-test):

| Module | Covers |
| --- | --- |
| `core` | `safeApiCall` error mapping, token decoding |
| `app` data and domain | response mappers, endpoint selection in the remote data source, trailer picking |
| `app` presentation | every ViewModel (Home, Search, List, Detail, Reviews) and the screen error mapping |

There are no instrumented or UI tests.
