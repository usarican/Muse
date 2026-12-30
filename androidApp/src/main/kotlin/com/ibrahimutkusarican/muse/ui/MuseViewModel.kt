package com.ibrahimutkusarican.muse.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import org.koin.core.context.GlobalContext
import org.koin.core.parameter.ParametersDefinition

/**
 * The shared ViewModel for a screen, from Koin. It lives as long as the screen is in the back stack.
 * Detail: `museViewModel { parametersOf(id, openGuide) }`.
 */
@Composable
inline fun <reified T : ViewModel> museViewModel(noinline parameters: ParametersDefinition? = null): T =
    viewModel { GlobalContext.get().get<T>(parameters = parameters) }
