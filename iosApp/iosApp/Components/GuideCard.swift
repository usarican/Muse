import SwiftUI

/// Marks AI content: a sparkle and where the text comes from, such as "On device · Apple Intelligence".
struct AiProvenance: View {
    let title: String

    var body: some View {
        HStack(spacing: MuseTheme.dimens.space8) {
            Image(systemName: "sparkles").accessibilityHidden(true)
            Text(title)
        }
        .museEyebrow()
        .foregroundStyle(MuseTheme.colors.aiText)
    }
}

/// The amber card around everything the Guide says: `GuideAnswer`, `GuidePreparing` or `GuideFailed`.
struct GuideCard<Content: View>: View {
    let provenance: String
    /// Shows the stop button. Set it only while an answer is being written.
    var onStop: (() -> Void)?
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space12) {
            HStack {
                AiProvenance(title: provenance)
                Spacer(minLength: MuseTheme.dimens.space8)
                if let onStop { StopButton(action: onStop) }
            }
            content
        }
        .padding(MuseTheme.dimens.space20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(MuseTheme.colors.aiContainer, in: MuseTheme.shapes.card)
        .overlay(MuseTheme.shapes.card.stroke(MuseTheme.colors.aiTintBorder, lineWidth: MuseTheme.dimens.hairline))
    }
}

private struct StopButton: View {
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Image(systemName: "stop.fill")
                .font(MuseTheme.typography.caption)
                .foregroundStyle(MuseTheme.colors.aiText)
                .dynamicTypeSize(...DynamicTypeSize.xLarge) // the circle does not grow
                .frame(width: MuseTheme.dimens.iconGround, height: MuseTheme.dimens.iconGround)
                .overlay(Circle().stroke(MuseTheme.colors.aiTintBorder, lineWidth: MuseTheme.dimens.hairline))
                .frame(width: MuseTheme.dimens.touchTarget, height: MuseTheme.dimens.touchTarget)
                .contentShape(Circle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Stop the Guide")
    }
}

/// The answer, while it is written and after.
struct GuideAnswer: View {
    let text: String
    let isStreaming: Bool
    /// Which facts of the museum's record were used.
    let basedOn: String
    /// Other ways to answer, such as Shorter. `onStyle` gets the index.
    let styles: [String]
    let onStyle: (Int) -> Void

    var body: some View {
        StreamingText(text: text, isStreaming: isStreaming)
        Divider().overlay(MuseTheme.colors.aiTintBorder)
        Text(basedOn)
            .font(MuseTheme.typography.caption)
            .foregroundStyle(MuseTheme.colors.textSecondary)
        WrappingRow {
            ForEach(styles.indices, id: \.self) { index in
                MuseChip(title: styles[index], isAi: true) { onStyle(index) }
            }
        }
    }
}

/// Text with a caret behind the last letter while `isStreaming`.
private struct StreamingText: View {
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    let text: String
    let isStreaming: Bool

    var body: some View {
        TimelineView(.animation(minimumInterval: 0.5, paused: !isStreaming || reduceMotion)) { timeline in
            let isOn = reduceMotion || Int(timeline.date.timeIntervalSinceReferenceDate * 2).isMultiple(of: 2)
            // A letter and not a drawn line: only a letter follows the text into the next row.
            Text(text) + Text(isStreaming ? "\u{2009}|" : "")
                .foregroundStyle(isOn ? MuseTheme.colors.aiText : .clear)
        }
        .museReading()
        .accessibilityElement()
        .accessibilityLabel(text)
        // Announced once, when it is complete: not at every new word.
        .onChange(of: isStreaming) { _, isStreaming in
            if !isStreaming { AccessibilityNotification.Announcement(text).post() }
        }
    }
}

/// The model is being made ready. `progress` goes from 0 to 1, or is nil when it is not known.
struct GuidePreparing: View {
    let message: String
    let progress: Double?

    var body: some View {
        Text(message).museReading()
        ProgressView(value: progress)
            .progressViewStyle(.linear)
            .tint(MuseTheme.colors.aiFill)
    }
}

/// The Guide could not answer. The rest of the screen still works.
struct GuideFailed: View {
    let title: String
    let message: String
    var retryTitle = String(localized: "Try again")
    let onRetry: () -> Void

    var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: MuseTheme.dimens.space12) {
            Image(systemName: "exclamationmark.triangle").accessibilityHidden(true)
            VStack(alignment: .leading, spacing: MuseTheme.dimens.space4) {
                Text(title)
                    .font(MuseTheme.typography.titleSection)
                    .accessibilityAddTraits(.isHeader)
                Text(message).museReading().foregroundStyle(MuseTheme.colors.textSecondary)
            }
        }
        MuseButton(title: retryTitle, systemImage: "arrow.clockwise", style: .guide, action: onRetry)
    }
}

struct GuideCardSample: View {
    private let provenance = "On device · Apple Intelligence"

    var body: some View {
        GuideCard(provenance: provenance, onStop: {}) {
            GuideAnswer(
                text: "Van Gogh painted his bedroom in the Yellow House in Arles three times. This 1889 version "
                    + "keeps the flat, bright color of the first: blue-violet walls, a red blanket",
                isStreaming: true,
                basedOn: "Based on the museum’s record: title, date, medium, description.",
                styles: ["Shorter", "Go deeper", "For kids"]
            ) { _ in }
        }
        GuideCard(provenance: provenance) {
            GuidePreparing(message: "Getting the Guide ready. This happens once.", progress: 0.4)
        }
        GuideCard(provenance: provenance) {
            GuideFailed(
                title: "The Guide lost its thread",
                message: "It couldn’t finish this answer on your iPhone. Nothing is wrong with your connection."
            ) {}
        }
    }
}

#Preview("Light") { GuideCardSample().previewSurface(.light) }
#Preview("Dark") { GuideCardSample().previewSurface(.dark) }
#Preview("Large text") { GuideCardSample().previewSurface().dynamicTypeSize(.accessibility3) }
