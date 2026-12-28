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
    val isFavorite: Boolean,
)
sealed interface DetailIntent {
    SelectTab(tab); ToggleFavorite; ChangeStyle(style); StopGuide; RetryGuide; Retry; Share; OpenDescription
}
sealed interface DetailEffect { ShareArtwork(title, url); ShowDescription }
```

## Behavior

- Details shows artist, date, medium, style and gallery. A missing field hides its row.
- The Guide starts when its tab is opened, not before. **Proposed:** Guide is the first tab when available.
- Leaving the screen or pressing Stop cancels generation. Text already shown stays after Stop.
- Changing the style starts a new answer.
- Below the Guide: "Based on the museum's record", with the fields used.
- `Unsupported`: no tabs, only Details and a one-line note.
- `Failed`: Try again, and the museum's description stays reachable.
- The museum's description is shown with its CC BY 4.0 credit. No description: the button is hidden, and the Guide uses the other fields.

## Accepted when

- [ ] A work that was opened before opens offline.
- [ ] The heart changes at once and is still set after a restart.
- [ ] Guide text streams and can be stopped.
- [ ] All four availability states can be reached with `FakeArtGuide`.
- [ ] Screen readers announce the Guide politely, not token by token.

## Tests

ViewModel: each `GuideState`, cancel on Stop and on clear, a style change restarts, a missing description. UI: tabs, hidden Guide, failed Guide.
