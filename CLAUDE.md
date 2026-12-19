# Hello (made with Shroud)

A Compose Multiplatform app for Android and iOS. Its owner edits it through Shroud by speaking or typing
changes, and is usually not a developer. Every change you make is shown in Shroud's live preview, then
committed and opened as a pull request. CI must pass before anything is merged.

## Layout

```
composeApp/src/commonMain/kotlin/com/shroudlabs/hello/
  App.kt                  Koin + theme + first screen (the entry Shroud runs)
  di/                     Koin: AppModule.kt (one module), started in App()
  designsystem/           HelloTheme and shared components
  data/                   repositories
  shroud/ShroudId.kt      Modifier.shroudId (do not edit)
  home/                   one package per screen
    HomeContract.kt       user actions (interface)
    HomeUiState.kt        sealed UI state
    HomeViewModel.kt      implements the contract, exposes uiState
    HomeScreen.kt         HomeRoute (gets the ViewModel) + HomeScreen (stateless)
    HomeContent.kt        the visible UI; previewed by Shroud's interpreter
composeApp/src/androidMain, iosMain   platform entry points only
androidApp/               Android application (MainActivity only; start things in App())
iosApp/                   Xcode project
api/                      OpenAPI specs
shroud.yaml               what Shroud previews; keep its paths in sync when moving files
```

## Rules

1. Write shared code in `commonMain`. Platform source sets hold entry points only.
2. Every screen `Foo` has `FooContract`, `FooUiState`, `FooViewModel`, `FooRoute` + `FooScreen`, and
   `FooContent`. User actions go through the contract: `FooContent` receives values and lambdas,
   never the ViewModel.
3. `FooUiState` is a sealed interface (`Loading`, `Loaded`, plus `Empty`/`Error` when needed).
   The ViewModel exposes one `uiState`: `combine` its sources, then
   `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Loading)`.
4. ViewModel methods are block-bodied and return `Unit`. Rethrow `CancellationException`; never show
   exception messages to the user.
5. Koin constructor injection only. Register new classes in `di/AppModule.kt`.
6. Versions in `gradle/libs.versions.toml` are pinned. Never change a version or add a dependency unless
   the user explicitly asks for it.
7. Never write secrets: no API keys, tokens, passwords, keystores, `google-services.json` or
   `GoogleService-Info.plist`. Config like that comes from CI secrets. This repository is public.
8. Backends: write or update the OpenAPI spec in `api/` first, then the client and repository.
9. Keep the code compiling for Android and iOS. Check with
   `./gradlew :androidApp:assembleDebug :composeApp:compileKotlinIosSimulatorArm64`.

## Preview subset (version 1)

Shroud previews `*Content.kt` files with an interpreter, not a compiler. Code in those files must stay
inside this subset, or the preview shows "Shroud can't preview this part" for the node. The entry
named in `shroud.yaml` must be a parameterless `@Composable`.

- Declarations: top-level `@Composable fun` with typed parameters (String, Int, Boolean, lists, lambdas)
  and default values; plain helper `fun`s; `data class` for UI models; `val`/`var` locals;
  `var x by remember { mutableStateOf(...) }`.
- Expressions: Int, String and Boolean literals, string templates, `+ - * / %`, comparisons,
  `&& || !`, assignments (`=`, `+=`, `++`, ...), `if`/`when` (statement and expression), `for` over
  lists and ranges, `while`, `listOf(...)`, data class properties, simple list/string helpers, lambdas.
  No `null`, `try`, `return`, `object` or other classes.
- Composables: `Column`, `Row`, `Box`, `Text`, `Button`, `OutlinedButton`, `TextButton`, `TextField`,
  `OutlinedTextField`, `LazyColumn`/`LazyRow` with `items(...)`/`item { }`, `Image(painterResource(Res.drawable.x))`
  (raster images only), `Spacer`, `Card`, `Scaffold`, `TopAppBar`, `MaterialTheme`, and the file's own
  `@Composable` functions. Do not nest a lazy list inside another lazy list in the same direction.
- Styling: `MaterialTheme.colorScheme.*`, `MaterialTheme.typography.*`, `Color(0xFF...)`, `Color.Red` etc.,
  `FontWeight`, `TextAlign`, `Arrangement`, `Alignment`, `RoundedCornerShape`, `CircleShape`.
- Modifiers: `padding`, `fillMaxWidth/Height/Size`, `size`, `width`, `height`, `background`, `clickable`,
  `weight` (inside Row/Column), `.shroudId("...")`.
- Effects: `LaunchedEffect(key) { ... }` with `delay(ms)` only.

Anything else (ViewModels, navigation, networking, other coroutines) belongs in the non-previewed files
until the subset grows. The subset version in `shroud.yaml` tells Shroud which interpreter rules apply.

## Shroud IDs

Give every composable call in a `*Content.kt` file a `Modifier.shroudId("<screen>/<name>")`, for example
`shroudId("home/title")`. IDs are unique, lower case, and stable: never rename an existing ID, because
Shroud uses it to know which element the user means by "this" or "here". `shroudId` only adds a hidden
semantics tag; it changes nothing visible in the built app.
