package com.bruno13palhano.metaldesign.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.rememberSceneSetupNavEntryDecorator
import kotlinx.serialization.Serializable

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navBackStack: NavBackStack = rememberNavBackStack(Home)
) {
    NavDisplay(
        modifier = modifier,
        entryDecorators = listOf(
            rememberSceneSetupNavEntryDecorator(),
            rememberSavedStateNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        backStack = navBackStack,
        onBack = { navBackStack.removeLastOrNull() }
    ) { key ->
        when (key) {
            Home -> NavEntry(key = key) { entry ->

            }

            is Drawing -> NavEntry(key = key) { entry ->

            }

            is Materials -> NavEntry(key = key) { entry ->

            }

            is CostSummary -> NavEntry(key = key) { entry ->
                
            }

            else -> {
                error("Unknown route: $key")
            }
        }
    }
}

@Serializable
data object Home : NavKey

@Serializable
data class Drawing(val id: String) : NavKey

@Serializable
data class Materials(val id: String) : NavKey

@Serializable
data class CostSummary(val id: String) : NavKey