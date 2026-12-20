# Hello (made with Shroud)

A Compose Multiplatform app for Android and iOS. Its owner edits it through Shroud by speaking or typing
changes, and is usually not a developer. Shroud compiles every change on the phone and runs the real app in
its live preview, then commits it and opens a pull request. CI must pass before anything is merged.

## Layout

```
composeApp/src/commonMain/kotlin/com/shroudlabs/hello/
  App.kt                  Koin + theme + first screen (the entry Shroud runs)
  di/                     Koin: AppModule.kt (one module), started in App()
  designsystem/           HelloTheme and shared components
  data/                   repositories
  shroud/ShroudId.kt      Modifier.shroudId (do not edit)
  main/                   the app's shell (top bar, bottom navigation)
  home/, stats/           one package per screen
    HomeContract.kt       user actions (interface)
    HomeUiState.kt        sealed UI state
    HomeViewModel.kt      implements the contract, exposes uiState
    HomeScreen.kt         HomeRoute (gets the ViewModel) + HomeScreen (stateless)
    HomeContent.kt        the visible UI (stateless)
composeApp/src/androidMain, iosMain   platform entry points only
androidApp/               Android application (MainActivity only; start things in App())
iosApp/                   Xcode project
api/                      OpenAPI specs
shroud.yaml               the composable Shroud runs (App); keep its path in sync when moving App.kt
.claude/skills/           how-to guides for agents (app-architecture: screens, state, DI, navigation)
```

## Rules

1. Write shared code in `commonMain`. Platform source sets hold entry points only.
2. Every screen `Foo` has `FooContract`, `FooUiState`, `FooViewModel`, `FooRoute` + `FooScreen`, and
   `FooContent`. User actions go through the contract: `FooContent` receives values and lambdas,
   never the ViewModel. The full pattern with examples (UiEvent, Koin, navigation, composable
   rules) is in `.claude/skills/app-architecture/SKILL.md`.
3. `FooUiState` is a sealed interface (`Loading`, `Loaded`, plus `Empty`/`Error` when needed).
   The ViewModel exposes one `uiState`: `combine` its sources, then
   `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Loading)`.
4. ViewModel methods are block-bodied and return `Unit`. Rethrow `CancellationException`; never show
   exception messages to the user.
5. Koin constructor injection only. Register new classes in `di/AppModule.kt`.
6. Versions in `gradle/libs.versions.toml` are pinned. Never change a version. The Shroud platform
   libraries listed there (dates, saving data on the device, networking, ...) are already on the phone:
   add one to `commonMain.dependencies` whenever a change needs it. Any other library only when the user
   explicitly asks for it.
7. Never write secrets: no API keys, tokens, passwords, keystores, `google-services.json` or
   `GoogleService-Info.plist`. Config like that comes from CI secrets. This repository is public.
8. Backends: write or update the OpenAPI spec in `api/` first, then the client and repository.
9. Keep the code compiling for Android and iOS. Check with
   `./gradlew :androidApp:assembleDebug :composeApp:compileKotlinIosSimulatorArm64`.

## Live preview

Shroud compiles the app on the phone with the same Kotlin compiler and libraries as the real build and
runs `App()` (named in `shroud.yaml`) embedded. Any Kotlin and Compose code that builds for Android and iOS
also runs in the preview, so use the normal Compose Multiplatform APIs (Material 3 components such as
`Switch`, `Slider` or `CircularProgressIndicator`, ViewModels, navigation, coroutines). The Shroud platform
libraries in `gradle/libs.versions.toml` are the ones the phone has (rule 6).

Keep `App()` a parameterless top-level `@Composable` that starts Koin itself: the preview runs it without
the Android `Application` class or the iOS app's init.

## Shroud IDs

Give every visible composable call in a `*Content.kt` file a `Modifier.shroudId("<screen>/<name>")`, for example
`shroudId("home/title")`. IDs are unique, lower case, and stable: never rename an existing ID, because
Shroud uses it to know which element the user means by "this" or "here". `shroudId` only adds a hidden
semantics tag; it changes nothing visible in the built app.
