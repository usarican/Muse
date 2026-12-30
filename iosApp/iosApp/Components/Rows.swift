import SwiftUI

/// Rows with a line between them, on one ground: Settings, and the facts on Detail.
struct RowGroup<Content: View>: View {
    var title: String?
    /// Small text below the rows.
    var footnote: String?
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space8) {
            if let title {
                Text(title)
                    .museEyebrow()
                    .foregroundStyle(MuseTheme.colors.textSecondary)
                    .padding(.horizontal, MuseTheme.dimens.space16)
                    .accessibilityAddTraits(.isHeader)
            }
            VStack(spacing: 0) {
                Group(subviews: content) { rows in
                    ForEach(rows) { row in
                        row
                        if row.id != rows.last?.id {
                            Divider().overlay(MuseTheme.colors.hairline)
                        }
                    }
                }
            }
            .background(MuseTheme.colors.fill, in: MuseTheme.shapes.tile)
            .clipShape(MuseTheme.shapes.tile)
            if let footnote {
                Text(footnote)
                    .font(MuseTheme.typography.caption)
                    .foregroundStyle(MuseTheme.colors.textSecondary)
                    .padding(.horizontal, MuseTheme.dimens.space16)
            }
        }
    }
}

/// A row of a group. What is at its end depends on the row: a value, a switch, an arrow.
struct MuseRow<Trailing: View>: View {
    let title: String
    var systemImage: String?
    /// An amber icon: only for the on-device AI.
    var isAi = false
    @ViewBuilder let trailing: Trailing

    var body: some View {
        HStack(spacing: MuseTheme.dimens.space12) {
            if let systemImage {
                Image(systemName: systemImage)
                    .foregroundStyle(isAi ? MuseTheme.colors.aiText : MuseTheme.colors.textPrimary)
                    .accessibilityHidden(true)
            }
            Text(title).font(MuseTheme.typography.body)
            Spacer(minLength: MuseTheme.dimens.space8)
            trailing
        }
        .padding(.horizontal, MuseTheme.dimens.space16)
        .padding(.vertical, MuseTheme.dimens.space12)
        .frame(minHeight: MuseTheme.dimens.controlLarge)
        .contentShape(Rectangle())
    }
}

/// A row that turns something on or off. `isAi` makes the switch amber.
struct SwitchRow: View {
    let title: String
    var systemImage: String?
    var isAi = false
    @Binding var isOn: Bool

    var body: some View {
        MuseRow(title: title, systemImage: systemImage, isAi: isAi) {
            Toggle(title, isOn: $isOn)
                .labelsHidden()
                .tint(isAi ? MuseTheme.colors.aiFill : MuseTheme.colors.textTertiary)
        }
        // One stop for VoiceOver: the title is not read again before the switch.
        .accessibilityRepresentation { Toggle(title, isOn: $isOn) }
    }
}

/// A row that opens something: a screen, a sheet, or a web page when `isExternal`.
struct LinkRow: View {
    let title: String
    var systemImage: String?
    var isExternal = false
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            MuseRow(title: title, systemImage: systemImage) {
                Image(systemName: isExternal ? "arrow.up.right" : "chevron.right")
                    .font(MuseTheme.typography.caption)
                    .foregroundStyle(MuseTheme.colors.textSecondary)
                    .accessibilityHidden(true)
            }
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(isExternal ? .isLink : [])
    }
}

/// One fact, such as Medium. A long value takes more lines.
struct FactRow: View {
    let title: String
    let value: String

    var body: some View {
        HStack(spacing: MuseTheme.dimens.space16) {
            Text(title).museSubhead().foregroundStyle(MuseTheme.colors.textSecondary)
            Spacer(minLength: 0)
            Text(value).font(MuseTheme.typography.body).multilineTextAlignment(.trailing)
        }
        .padding(.horizontal, MuseTheme.dimens.space16)
        .padding(.vertical, MuseTheme.dimens.space12)
        .frame(minHeight: MuseTheme.dimens.controlLarge)
        .accessibilityElement(children: .combine)
    }
}

/// The state of the on-device model, such as Ready.
struct AiStatus: View {
    let title: String

    var body: some View {
        HStack(spacing: MuseTheme.dimens.space8) {
            Circle().frame(width: MuseTheme.dimens.space8, height: MuseTheme.dimens.space8)
            Text(title).museSubhead()
        }
        .foregroundStyle(MuseTheme.colors.aiText)
    }
}

struct RowsSample: View {
    var body: some View {
        RowGroup {
            FactRow(title: "Artist", value: "Vincent van Gogh")
            FactRow(title: "Medium", value: "Oil on canvas, mounted on panel, in the original frame")
        }
        RowGroup(title: "On-device Guide") {
            SwitchRow(title: "Guide and smart search", systemImage: "sparkles", isAi: true, isOn: .constant(true))
            MuseRow(title: "Model") { AiStatus(title: "Ready") }
        }
        RowGroup(title: "About") {
            LinkRow(title: "Open-source licenses") {}
            LinkRow(title: "Source code on GitHub", isExternal: true) {}
        }
    }
}

#Preview("Light") { RowsSample().previewSurface(.light) }
#Preview("Dark") { RowsSample().previewSurface(.dark) }
#Preview("Large text") { RowsSample().previewSurface().dynamicTypeSize(.accessibility3) }
