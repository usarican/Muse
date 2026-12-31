# On-device AI

Why on the device: [ADR 0006](adr/0006-on-device-ai.md). The app is complete without it.

## Two features, no more

- **Guide** (Detail): a short text about the work, streamed as it is written. It uses only the museum's record. Below it: a source line, and Shorter / Go deeper / For kids.
- **Smart search**: "calm blue paintings of water" becomes a `SearchIntent`, shown as chips the user can remove.

## Contract (`core:ai`)

```kotlin
interface ArtGuide {
    val availability: StateFlow<GuideAvailability>
    suspend fun check()
    suspend fun prepare()
    fun explain(record: ArtworkRecord, style: GuideStyle): Flow<GuideAnswer>
    suspend fun interpret(query: String): SearchIntent?
}

sealed interface GuideAvailability {
    data object Ready : GuideAvailability
    data object Downloadable : GuideAvailability
    data class Downloading(val progress: Float) : GuideAvailability
    data object Unsupported : GuideAvailability
    data class Failed(val reason: GuideError) : GuideAvailability
}

sealed interface GuideAnswer {
    data class Text(val text: String) : GuideAnswer
    data class Failed(val reason: GuideError) : GuideAnswer
}
```

- **`GuideAnswer`, not `String`:** a `Flow<String>` can only report a failure by throwing, and exceptions must not reach a ViewModel. `Failed` is always the last item, and text sent before it stays valid.
- **`Text` holds the whole answer so far.** Foundation Models streams it that way. ML Kit streams pieces, so the Android `ArtGuide` joins them.
- **`check()`** asks the device and never downloads. Every screen that shows the Guide or smart search calls it when it opens. Before the first call the state is `Unsupported`.
- **`prepare()`** downloads the model if needed. The download is large, so only the user starts it: by opening the Guide tab, by coming through a Guide button, or with "Try again" after a failure. Until then the state is `Downloadable`.
- **`CheckedArtGuide`** wraps the platform's `ArtGuide`. It asks the model only when it is `Ready`, checks the output, and turns exceptions into `GuideError` (or null for search). Koin must provide the wrapped one, never the platform's own.
- **`SwitchedArtGuide`** is what ViewModels use. It follows Settings: the device's guide, the demo in debug builds, or none. Turned off it is `Unsupported`, so no screen has to know about the switch. After it is turned on, `check()` has to be called again.
- **`QuotaExceeded`** is its own `GuideError`, because only waiting helps. The user reads "try again later", and nothing retries by itself.

`GuideError` is a small enum in `core:ai`. `presentation` maps it to `UiText`, because `core:ai` must not depend on `presentation`. `ArtworkRecord` and `SearchIntent` (color, mood, subject, period, keywords) live in `core:domain`. `ArtworkRecord` holds plain text, so whoever builds it removes HTML first.

## Platforms

| | Android | iOS |
| --- | --- | --- |
| Model | Gemini Nano | Apple's on-device model |
| API | ML Kit GenAI Prompt API | Foundation Models |
| Structured output | Ask for JSON, read it with `parseSearchIntent()` | `@Generable` |
| Written in | Kotlin, `androidApp` | Swift, passed to `initKoin()` |

### Android details

- **`checkStatus()`** maps to `Ready`, `Downloadable` or `Unsupported`. ML Kit's own `DOWNLOADING` is `Downloadable` too, and `prepare()` joins that download. Without AICore, the system app that runs the model, it says unavailable. Errors that mean "this device cannot" are `Unsupported` too. Any other error is `Failed`.
- **`prepare()`** downloads only while someone waits for it. If the caller is cancelled, the state goes back to `Downloadable`, and the next time the Guide is opened it carries on.
- **System instructions** need Gemini Nano v3. On older versions the rules go in front of the record in the same prompt.
- **Limits:** ML Kit works only while the app is in the foreground and has a [quota per app](https://developers.google.com/ml-kit/genai). Google gives no numbers.
  - `BUSY`: too many requests in a short time. `PER_APP_BATTERY_USE_QUOTA_EXCEEDED`: too many in a long time, such as a day. Both are `QuotaExceeded`.
  - `BACKGROUND_USE_BLOCKED` is `Unknown`: the user is back in the app when they read it, so a plain "Try again" is right.
  - In search there is no message: `interpret()` returns null and the query is used as keywords.

## Fallbacks

| State | Guide | Search |
| --- | --- | --- |
| `Ready` | Streams | Chips |
| `Downloadable` | The download starts when the Guide is opened | Keywords |
| `Downloading` | Progress | Keywords |
| `Unsupported` | Tab hidden, one-line note | Keywords |
| `Failed` | Museum's description + Try again (`prepare()`) | Keywords |
| Quota used up | Museum's description + "try again later" | Keywords |
| `interpret()` returns null | – | The query is used as keywords |

## Prompt rules

- Give the model the record and nothing else. Tell it to say nothing that is not in the record.
- Prompts are in `core:ai`, in one file (`GuidePrompts.kt`), with a test for each.
- Both models have about 4,000 tokens for prompt and answer together, so the description is cut at 4,000 characters.
- Output is checked before it is shown: length, empty answer, valid JSON for search. An answer that runs far past the length we asked for is cut after a full sentence, and the model is stopped.

## Testing without the hardware

- **Android emulator:** Gemini Nano does not run there. The real implementation reports `Unsupported`. Debug builds have a switch in Settings that turns on `FakeArtGuide`. It plays a download and then answers. Turning the Guide off shows `Unsupported`, and `Failed` is reached in tests and previews with `show()`. The screen shows a "Demo" label.
- **iOS Simulator:** uses the Mac's model. Needs Apple silicon, macOS 26 or later and Apple Intelligence turned on. Until T19 the device's guide on iOS is `Unsupported`, and only the Demo Guide of debug builds answers. Its switch comes with T17.
- The README says plainly what was and was not tried on a real device.
