[![SRG Data Provider logo](https://github.com/SRGSSR/srgdataprovider-apple/blob/master/docs/README-images/logo.png)](https://github.com/SRGSSR/srgdataprovider-android)

## About

The SRG Data Provider library provides a simple way to retrieve metadata for all SRG SSR business units in a common format.

The library provides:

* Requests with [Retrofit](https://github.com/square/retrofit) to get the usual metadata associated with SRG SSR productions.
* [KotlinX Serialization](https://github.com/Kotlin/kotlinx.serialization) serialization and deserialization.
* A flat object model to easily access the data relevant to front-end users.
* Paged lists with [Paging 3](https://developer.android.com/topic/libraries/architecture/paging/v3-overview), ready to display in an infinite list.

## Modules

| Module | Artifact | Content |
| --- | --- | --- |
| `data` | `ch.srg.data.provider:data` | The data model (medias, shows, chapters, …) and its JSON serialization. |
| `dataprovider-retrofit` | `ch.srg.data.provider:dataprovider-retrofit` | `IlService`, the Retrofit service for the Integration Layer, and the helpers to create it. Includes `data`. |
| `dataprovider-paging` | `ch.srg.data.provider:dataprovider-paging` | `DataProviderPaging`, which returns lists as `Flow<PagingData<T>>`. Includes `dataprovider-retrofit`. |
| `dataproviderdemo` | Not published | A demo app. See [Demo](#demo). |

## Requirements

* Android 5.0 (API 21) or newer.
* Your app must compile against API 37 (`compileSdk = 37`), which OkHttp 5.5 requires.
* The library is built with Kotlin 2.5.

## Installation

The libraries are published to [GitHub Packages](https://github.com/SRGSSR/srgdataprovider-android/packages). GitHub Packages needs a GitHub account and a [personal access token](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-gradle-registry#authenticating-to-github-packages) with the `read:packages` scope, even for public packages.

Add the repository in `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://maven.pkg.github.com/SRGSSR/srgdataprovider-android")
            credentials {
                username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("USERNAME")
                password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
```

Then add the module you need. Each module includes the ones below it, so one line is enough:

```kotlin
dependencies {
    implementation("ch.srg.data.provider:dataprovider-paging:<version>")
    // or, without paging:
    // implementation("ch.srg.data.provider:dataprovider-retrofit:<version>")
}
```

The versions are listed in the [tags](https://github.com/SRGSSR/srgdataprovider-android/tags).

## Usage

Create the service once, for example in your dependency injection setup:

```kotlin
val ilService = IlServiceModule.createIlService(
    httpClient = OkHttpModule.createOkHttpClient(context),
    ilHost = IlHost.PROD,
)
```

Call `IlService` directly for a single request. It uses suspend functions:

```kotlin
val media: Media = ilService.getMediaByUrn("urn:rts:video:1234")
```

Use `DataProviderPaging` for lists that load the next page when the user scrolls. Cache the flow in a `ViewModel`, so the loaded pages survive configuration changes:

```kotlin
class LatestEpisodesViewModel(ilService: IlService) : ViewModel() {
    val latestEpisodes: Flow<PagingData<Media>> = DataProviderPaging(ilService)
        .getTvLatestEpisodes(Bu.RTS)
        .cachedIn(viewModelScope)
}
```

A refresh (for example from pull-to-refresh) always reloads a paged list from its first page.

## Demo

The `dataproviderdemo` app shows the latest RTS TV episodes in a Jetpack Compose list. It uses `DataProviderPaging`:

* Scrolling to the end of the list loads the next page.
* Pulling down reloads the list from the first page.
* Errors show a message, with a Retry button when loading the next page fails.

The demo requires Android 7.0 (API 24), because of Compose Material 3. The published libraries keep supporting API 21.

## Development

You need JDK 17 or newer. The main commands:

* `./gradlew assembleDebug`: build all modules.
* `./gradlew testDebug`: run the unit tests.
* `./gradlew lintDebug`: run Android Lint.
* `./gradlew detekt`: run [detekt](https://detekt.dev) with the rules in `config/detekt.yml`.
* `./gradlew publishToMavenLocal`: publish the libraries to your local Maven repository, to try them in another project.

The first build installs a Git pre-commit hook that runs detekt before each commit. The same checks run on every pull request.

## Contributing

Contributions are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) and our [code of conduct](CODE_OF_CONDUCT.md) first.

## License

See the [LICENSE](LICENSE) file.
