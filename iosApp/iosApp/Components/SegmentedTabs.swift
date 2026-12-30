import SwiftUI

struct Segment {
    let title: String
    /// Puts the amber sparkle in front: the Guide tab on Detail.
    var isAi = false
}

/// Pick one of a few: Guide or Details on Detail.
struct SegmentedTabs: View {
    let segments: [Segment]
    let selectedIndex: Int
    let onSelect: (Int) -> Void

    var body: some View {
        HStack(spacing: 0) {
            ForEach(segments.indices, id: \.self) { index in
                let isSelected = index == selectedIndex
                Button { onSelect(index) } label: {
                    HStack(spacing: MuseTheme.dimens.space8) {
                        if segments[index].isAi {
                            Image(systemName: "sparkles")
                                .foregroundStyle(MuseTheme.colors.aiText)
                                .accessibilityHidden(true)
                        }
                        Text(segments[index].title)
                            .lineLimit(1)
                            .minimumScaleFactor(0.5)
                    }
                    .museSubhead(.semibold)
                    .foregroundStyle(isSelected ? MuseTheme.colors.textPrimary : MuseTheme.colors.textSecondary)
                    .padding(.horizontal, MuseTheme.dimens.space8)
                    .frame(maxWidth: .infinity, minHeight: MuseTheme.dimens.touchTarget)
                    .background(isSelected ? MuseTheme.colors.hairline : .clear, in: Capsule())
                    .contentShape(Capsule())
                }
                .buttonStyle(.plain)
                .accessibilityAddTraits(isSelected ? .isSelected : [])
            }
        }
        .padding(MuseTheme.dimens.segmentInset)
        .background(MuseTheme.colors.fill, in: Capsule())
        .overlay(Capsule().stroke(MuseTheme.colors.hairline, lineWidth: MuseTheme.dimens.hairline))
    }
}

struct SegmentedTabsSample: View {
    private let tabs = [Segment(title: "Guide", isAi: true), Segment(title: "Details")]

    var body: some View {
        SegmentedTabs(segments: tabs, selectedIndex: 0) { _ in }
        SegmentedTabs(segments: tabs, selectedIndex: 1) { _ in }
    }
}

#Preview("Light") { SegmentedTabsSample().previewSurface(.light) }
#Preview("Dark") { SegmentedTabsSample().previewSurface(.dark) }
#Preview("Large text") { SegmentedTabsSample().previewSurface().dynamicTypeSize(.accessibility3) }
