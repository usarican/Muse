# On-device AI

Why on the device: [ADR 0006](adr/0006-on-device-ai.md). The app is complete without it.

## Two features, no more

- **Guide** (Detail): a short text about the work, streamed as it is written. It uses only the museum's record. Below it: a source line, and Shorter / Go deeper / For kids.
- **Smart search**: "calm blue paintings of water" becomes a `SearchIntent`, shown as chips the user can remove.

## Contract (`core:ai`)

```kotlin
interface ArtGuide {
    val availability: StateFlow<GuideAvailability>
    fun explain(record: ArtworkRecord, style: GuideStyle): Flow<String>
    suspend fun interpret(query: String): SearchIntent?
}

sealed interface GuideAvailability {
    data object Ready : GuideAvailability
    data class Downloading(val progress: Float) : GuideAvailability
    data object Unsupported : GuideAvailability
    data class Failed(val reason: GuideError) : GuideAvailability
}
```

`GuideError` is a small enum in `core:ai`. `presentation` maps it to `UiText`, because `core:ai` must not depend on `presentation`. `ArtworkRecord` and `SearchIntent` (color, mood, subject, period, keywords) live in `core:domain`.

## Platforms

| | Android | iOS |
| --- | --- | --- |
| Model | Gemini Nano | Apple's on-device model |
| API | ML Kit GenAI Prompt API | Foundation Models |
| Structured output | Ask for JSON, parse with kotlinx.serialization | `@Generable` |
| Written in | Kotlin, `androidApp` | Swift, passed to `initKoin()` |

## Fallbacks

| State | Guide | Search |
| --- | --- | --- |
| `Ready` | Streams | Chips |
| `Downloading` | Progress | Keywords |
| `Unsupported` | Tab hidden, one-line note | Keywords |
| `Failed` | Museum's description + Try again | Keywords |
| `interpret()` returns null | – | The query is used as keywords |

## Prompt rules

- Give the model the record and nothing else. Tell it to say nothing that is not in the record.
- Prompts are in `core:ai`, in one file, with a test for each.
- Output is checked before it is shown: length, empty answer, valid JSON for search.

## Testing without the hardware

- **Android emulator:** Gemini Nano does not run there. The real implementation reports `Unsupported`. Debug builds have a switch in Settings that turns on `FakeArtGuide`, which goes through all four states. The screen shows a "Demo" label.
- **iOS Simulator:** uses the Mac's model. Needs Apple silicon, macOS 26 or later and Apple Intelligence turned on. Until then iOS uses `FakeArtGuide` too.
- The README says plainly what was and was not tried on a real device.
