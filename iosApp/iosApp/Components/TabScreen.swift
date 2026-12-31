import SwiftUI

/// The first screen of a tab: a large title that scrolls away, and then a small one in the bar.
struct TabScreen<Accessory: View, Content: View>: View {
    @State private var isTitleScrolledAway = false
    let title: String
    /// A small line above the title.
    var eyebrow: String?
    /// Next to the title.
    @ViewBuilder var accessory: Accessory
    @ViewBuilder let content: Content

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: MuseTheme.dimens.space20) {
                ViewThatFits(in: .horizontal) {
                    HStack {
                        titles
                        Spacer(minLength: MuseTheme.dimens.space12)
                        accessory
                    }
                    VStack(alignment: .leading, spacing: MuseTheme.dimens.space12) {
                        titles
                        accessory
                    }
                }
                content
            }
            .padding(.horizontal, MuseTheme.dimens.screenMargin)
            .padding(.bottom, MuseTheme.dimens.space24)
        }
        .onScrollGeometryChange(for: Bool.self) {
            $0.contentOffset.y + $0.contentInsets.top > 60
        } action: { _, isAway in
            isTitleScrolledAway = isAway
        }
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .principal) {
                Text(title).font(MuseTheme.typography.body.weight(.semibold))
                    .opacity(isTitleScrolledAway ? 1 : 0)
                    .accessibilityHidden(true) // the large title is read already
            }
        }
    }

    private var titles: some View {
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space4) {
            if let eyebrow { Text(eyebrow).museEyebrow().foregroundStyle(MuseTheme.colors.textSecondary) }
            Text(title).font(MuseTheme.typography.titleLarge).accessibilityAddTraits(.isHeader)
        }
    }
}

/// Shows the choice, and opens the others in a menu.
struct ChoiceMenu<Choice: Hashable>: View {
    let title: String
    let choices: [Choice]
    let selected: Choice
    let name: (Choice) -> String
    let onSelect: (Choice) -> Void

    var body: some View {
        Menu {
            Picker(title, selection: Binding { selected } set: { onSelect($0) }) {
                ForEach(choices, id: \.self) { Text(name($0)) }
            }
        } label: {
            HStack(spacing: MuseTheme.dimens.space8) {
                Text(name(selected)).museSubhead(.semibold)
                Image(systemName: "chevron.up.chevron.down").font(MuseTheme.typography.caption)
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(title)
        .accessibilityValue(name(selected))
    }
}
