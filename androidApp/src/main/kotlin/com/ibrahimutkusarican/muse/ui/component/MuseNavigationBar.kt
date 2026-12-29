package com.ibrahimutkusarican.muse.ui.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** The four top-level screens, in the order of the bar. */
enum class MuseTab(
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    @DrawableRes val selectedIcon: Int,
) {
    Discover(R.string.tab_discover, R.drawable.ic_dashboard, R.drawable.ic_dashboard_filled),
    Search(R.string.tab_search, R.drawable.ic_search, R.drawable.ic_search),
    Favorites(R.string.tab_favorites, R.drawable.ic_favorite, R.drawable.ic_favorite_filled),
    Settings(R.string.tab_settings, R.drawable.ic_settings, R.drawable.ic_settings_filled),
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MuseNavigationBar(selected: MuseTab, onSelect: (MuseTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = MuseTheme.colors
    ShortNavigationBar(
        modifier = modifier,
        containerColor = colors.surfaceContainer,
        contentColor = colors.textSecondary,
    ) {
        for (tab in MuseTab.entries) {
            val isSelected = tab == selected
            ShortNavigationBarItem(
                selected = isSelected,
                onClick = { onSelect(tab) },
                icon = {
                    Icon(
                        painter = painterResource(if (isSelected) tab.selectedIcon else tab.icon),
                        contentDescription = null,
                        modifier = Modifier.size(MuseTheme.dimens.icon),
                    )
                },
                label = {
                    OneLineLabel(stringResource(tab.label), MuseTheme.typography.labelMedium)
                },
                colors = ShortNavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onPrimaryContainer,
                    selectedTextColorTopIconPosition = colors.textPrimary,
                    selectedTextColorStartIconPosition = colors.textPrimary,
                    selectedIndicatorColor = colors.primaryContainer,
                    unselectedIconColor = colors.textSecondary,
                    unselectedTextColor = colors.textSecondary,
                ),
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun MuseNavigationBarPreview() = MuseTheme {
    MuseNavigationBar(selected = MuseTab.Discover, onSelect = {})
}
