import SwiftUI

/// A tappable word or two: another style of answer, a search to try. `isAi` makes it amber.
struct MuseChip: View {
    let title: String
    var isAi = false
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .museSubhead(.semibold)
                .foregroundStyle(isAi ? MuseTheme.colors.aiText : MuseTheme.colors.textPrimary)
                .chipGround(fill: .clear, edge: isAi ? MuseTheme.colors.aiTintBorder : MuseTheme.colors.hairline)
        }
        .buttonStyle(.plain)
    }
}

/// One part of a search that the AI understood, such as Color, Blue. Tapping it removes it.
struct UnderstoodChip: View {
    let kind: String
    let value: String
    let onRemove: () -> Void

    var body: some View {
        Button(action: onRemove) {
            HStack(spacing: MuseTheme.dimens.space8) {
                HStack(spacing: MuseTheme.dimens.space4) {
                    Text(kind).museSubhead()
                    Text(value).museSubhead(.semibold)
                }
                Image(systemName: "xmark").font(MuseTheme.typography.caption)
            }
            .foregroundStyle(MuseTheme.colors.onAiContainer)
            .chipGround(fill: MuseTheme.colors.aiContainer, edge: MuseTheme.colors.aiTintBorder)
        }
        .buttonStyle(.plain)
        .accessibilityLabel("\(kind) \(value)")
        .accessibilityHint("Removes it from the search")
    }
}

private extension View {
    func chipGround(fill: Color, edge: Color) -> some View {
        padding(.horizontal, MuseTheme.dimens.space12)
            .padding(.vertical, MuseTheme.dimens.space4)
            .frame(minHeight: MuseTheme.dimens.chip)
            .background(fill, in: Capsule())
            .overlay(Capsule().stroke(edge, lineWidth: MuseTheme.dimens.hairline))
            .frame(minHeight: MuseTheme.dimens.touchTarget)
            .contentShape(Rectangle())
    }
}

/// Puts its children in rows, and starts a new row when one is full.
struct WrappingRow: Layout {
    var spacing: CGFloat = MuseTheme.dimens.space8

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let rows = rows(width: proposal.width ?? .infinity, subviews)
        return CGSize(
            width: proposal.width ?? rows.map(\.width).max() ?? 0,
            height: rows.map(\.height).reduce(0, +)
        )
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        var y = bounds.minY
        for row in rows(width: bounds.width, subviews) {
            var x = bounds.minX
            for index in row.indices {
                let size = subviews[index].sizeThatFits(ProposedViewSize(width: bounds.width, height: nil))
                subviews[index].place(at: CGPoint(x: x, y: y), proposal: ProposedViewSize(size))
                x += size.width + spacing
            }
            y += row.height
        }
    }

    private struct Row {
        var indices: [Int] = []
        var width: CGFloat = 0
        var height: CGFloat = 0
    }

    private func rows(width: CGFloat, _ subviews: Subviews) -> [Row] {
        var rows = [Row()]
        for index in subviews.indices {
            let size = subviews[index].sizeThatFits(ProposedViewSize(width: width, height: nil))
            let gap = rows[rows.count - 1].indices.isEmpty ? 0 : spacing
            if gap > 0, rows[rows.count - 1].width + gap + size.width > width { rows.append(Row()) }
            let start = rows[rows.count - 1].indices.isEmpty ? 0 : spacing
            rows[rows.count - 1].indices.append(index)
            rows[rows.count - 1].width += start + size.width
            rows[rows.count - 1].height = max(rows[rows.count - 1].height, size.height)
        }
        return rows
    }
}

struct ChipsSample: View {
    var body: some View {
        WrappingRow {
            MuseChip(title: "calm blue water") {}
            MuseChip(title: "Shorter", isAi: true) {}
        }
        WrappingRow {
            UnderstoodChip(kind: "Color", value: "Blue") {}
            UnderstoodChip(kind: "Mood", value: "Calm") {}
            UnderstoodChip(kind: "Subject", value: "Water") {}
        }
    }
}

#Preview("Light") { ChipsSample().previewSurface(.light) }
#Preview("Dark") { ChipsSample().previewSurface(.dark) }
#Preview("Large text") { ChipsSample().previewSurface().dynamicTypeSize(.accessibility3) }
