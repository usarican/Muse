package com.ibrahimutkusarican.muse.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.presentation.Footer
import com.ibrahimutkusarican.muse.ui.resolve

/** What is below the last work of a paged list. */
@Composable
fun PagedFooter(footer: Footer, onRetry: () -> Unit) = when (footer) {
    Footer.Idle -> Unit
    Footer.LoadingMore -> LoadingFooter(stringResource(R.string.footer_loading))
    Footer.EndReached -> EndFooter(stringResource(R.string.footer_end))
    is Footer.Error -> ErrorFooter(
        title = footer.error.resolve(),
        supporting = stringResource(R.string.footer_error_supporting),
        retryLabel = stringResource(R.string.retry),
        onRetry = onRetry,
    )
    is Footer.Offline -> OfflineFooter(
        title = stringResource(R.string.footer_offline_title),
        supporting = stringResource(R.string.footer_offline_supporting),
        retryLabel = stringResource(R.string.try_again),
        onRetry = onRetry,
    )
}
