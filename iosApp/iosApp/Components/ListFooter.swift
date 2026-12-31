import SwiftUI

/// The end of a paged list. There is one for each state of `Footer` that shows something.
struct LoadingFooter: View {
    let title: String

    var body: some View {
        HStack(spacing: MuseTheme.dimens.space12) {
            ProgressView()
            Text(title).museSubhead().foregroundStyle(MuseTheme.colors.textSecondary)
        }
        .padding(MuseTheme.dimens.space16)
        .frame(maxWidth: .infinity)
        .accessibilityElement(children: .combine)
    }
}

/// The next page failed, or there is no connection for it. The works above stay where they are.
struct RetryFooter: View {
    /// The least width that is still nice to read. It grows with the text size.
    @ScaledMetric(relativeTo: .title2) private var readableWidth: CGFloat = MuseTheme.dimens.illustration
    let title: String
    let message: String
    let systemImage: String
    var retryTitle = String(localized: "Retry")
    let onRetry: () -> Void

    var body: some View {
        // The button moves below the message when large text leaves no room beside it.
        ViewThatFits(in: .horizontal) {
            HStack(spacing: MuseTheme.dimens.space12) {
                texts.frame(
                    minWidth: readableWidth,
                    idealWidth: readableWidth,
                    maxWidth: .infinity,
                    alignment: .leading
                )
                button
            }
            VStack(alignment: .leading, spacing: MuseTheme.dimens.space12) {
                texts
                button
            }
        }
        .padding(MuseTheme.dimens.space16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .cardGround()
    }

    private var button: some View {
        MuseButton(title: retryTitle, style: .glass, action: onRetry).fixedSize()
    }

    private var texts: some View {
        HStack(spacing: MuseTheme.dimens.space12) {
            Image(systemName: systemImage).accessibilityHidden(true)
            VStack(alignment: .leading, spacing: MuseTheme.dimens.space4) {
                Text(title).font(MuseTheme.typography.titleSection)
                Text(message).museSubhead().foregroundStyle(MuseTheme.colors.textSecondary)
            }
        }
        .accessibilityElement(children: .combine)
    }
}

/// The last work of the collection.
struct EndFooter: View {
    let title: String

    var body: some View {
        Text(title)
            .museSubhead()
            .foregroundStyle(MuseTheme.colors.textSecondary)
            .padding(MuseTheme.dimens.space24)
            .frame(maxWidth: .infinity)
    }
}

struct ListFooterSample: View {
    var body: some View {
        LoadingFooter(title: "Loading page 2")
        RetryFooter(
            title: "Page 3 timed out",
            message: "Your place in the list is kept.",
            systemImage: "exclamationmark.triangle"
        ) {}
        RetryFooter(
            title: "Connect to load more",
            message: "That’s everything saved on this iPhone.",
            systemImage: "icloud.slash"
        ) {}
        EndFooter(title: "You’ve seen it all")
    }
}

#Preview("Light") { ListFooterSample().previewSurface(.light) }
#Preview("Dark") { ListFooterSample().previewSurface(.dark) }
#Preview("Large text") { ListFooterSample().previewSurface().dynamicTypeSize(.accessibility3) }
