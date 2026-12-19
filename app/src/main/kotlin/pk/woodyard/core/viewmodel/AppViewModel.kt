package pk.woodyard.core.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import pk.woodyard.app.AppContainer
import pk.woodyard.app.WoodYardApplication

/**
 * Creates a ViewModel scoped to the current navigation entry and hands it the app container and the route
 * arguments. Keeps every screen's wiring to a single line, with no per-screen factory classes.
 *
 * Kotlin analogy: `useMemo` per route, with the DI container passed in like a React context value.
 */
@Composable
inline fun <reified VM : ViewModel> appViewModel(
    key: String? = null,
    crossinline create: (AppContainer, SavedStateHandle) -> VM,
): VM {
    val container = (LocalContext.current.applicationContext as WoodYardApplication).container
    return viewModel(
        key = key,
        factory = viewModelFactory {
            initializer { create(container, createSavedStateHandle()) }
        },
    )
}
