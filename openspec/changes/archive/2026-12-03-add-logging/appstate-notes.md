# AppState Transform: what was read (task 1.3)

Version read: `androidx.appstate.transform:transform:1.0.0-alpha03` and `transform-testing:1.0.0-alpha03`, from the sources jars in the Gradle cache, on 2026-12-03.

- `transform(initialValue, scope, container, dispatcher, onUpdate)` runs a headless Compose `Recomposer` and `Composition` on `dispatcher`; `onUpdate` is an ordinary composable called with the previous value. `remember`, `LaunchedEffect`, `rememberCoroutineScope` and `collectAsState` therefore work inside it, and `delay` in an effect runs on that dispatcher.
- Without a `MonotonicFrameClock` in the context it uses its own headless clock.
- `transformTest { }` wraps `runTest` and offers `testDispatcher`, `backgroundScope`, `advance()`, `advanceTimeBy(duration)` and `advanceUntilIdle()`, so effect delays advance with virtual time.
- bksd's `screenState` forwards to `transform` with the provider's default dispatcher.
