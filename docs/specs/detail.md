# Detail

One work: image, facts, and the Guide.

Screens: `design/screens/{ios,android}/detail-*.webp`, `error-guide`

## Contract

```kotlin
data class DetailState(
    val artwork: ArtworkUi?,
    val content: Content,
    val tab: DetailTab,              // Guide, Details
    val guide: GuideState,           // Hidden, Preparing(progress), Idle, Streaming(text), Done(text), Failed(UiText)
    val guideStyle: GuideStyle,      // Standard, Shorter, Deeper, Kids
    val guideSources: List<GuideSource>, // Title, Artist, Date, Medium, Style, Description
    val isDemoGuide: Boolean,
    val isGuideNoteVisible: Boolean,
    val isFavorite: Boolean,
)
sealed interface DetailIntent {
    SelectTab(tab); ToggleFavorite; ChangeStyle(style); StopGuide; RetryGuide; Retry; Share; OpenDescription; GoBack
}
sealed interface DetailEffect { ShareArtwork(title, url); ShowDescription }
```

## Behavior

- Details shows artist, date, medium, style and gallery. A missing field hides its row.
- The Guide starts when its tab is opened, not before. That also starts the model's download, if the phone does not have it yet. Guide is the first tab when available, but Details is the open one: every answer costs battery and quota. Coming from a Guide button opens the Guide tab.
- Leaving the screen or pressing Stop cancels generation. Text already shown stays after Stop.
- Changing the style starts a new answer.
- Below the Guide: "Based on the museum's record", with the fields used (`guideSources`).
- `Unsupported`: no tabs, only Details and a one-line note. The note waits until the device was asked (`isGuideNoteVisible`).
- `Failed`: Try again, and the text written so far goes away. A used up quota says "try again later", and nothing is retried by itself.
- In every failure the museum's description stays reachable.
- Clearing the cache does not empty a work that is open.
- The museum's description is shown with its CC BY 4.0 credit. No description: the button is hidden, and the Guide uses the other fields.

## Accepted when

Ticked means seen on Android, on an emulator (T14), and on iOS, in a simulator (T16). Not tried on iOS: the Stop button.

- [x] A work that was opened before opens offline.
- [x] The heart changes at once and is still set after a restart.
- [x] Guide text streams and can be stopped.
- [x] All availability states can be reached with `FakeArtGuide`. (The demo switch cannot fail. That state was seen with a temporary change, and previews show it.)
- [ ] Screen readers announce the Guide politely, not token by token. (Open: T22.)

## Tests

ViewModel: each `GuideState`, cancel on Stop and on clear, a style change restarts, a missing description. UI: tabs, hidden Guide, failed Guide.
