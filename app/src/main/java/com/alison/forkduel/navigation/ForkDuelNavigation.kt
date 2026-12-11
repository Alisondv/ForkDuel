package com.alison.forkduel.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.alison.forkduel.ChallengeInfo
import com.alison.forkduel.ui.home.HomeScreen
import com.alison.forkduel.ui.profile.ProfileScreen
import com.alison.forkduel.ui.result.DuelResultScreen
import kotlinx.serialization.Serializable

// ---- Routes ----
// In Navigation 3 a "route" is just a key object placed on the back stack.
// They're @Serializable so rememberNavBackStack can save/restore the whole
// stack (including arguments) across configuration changes and process death.

@Serializable
data object HomeRoute : NavKey

// The argument (the chosen challenge) is a normal constructor property.
// ChallengeInfo is @Serializable too, so it's saved along with the route.
@Serializable
data class DuelResultRoute(val challenge: ChallengeInfo) : NavKey

@Serializable
data object ProfileRoute : NavKey

// ---- Navigation host ----
// The back stack is a plain observable list of routes:
// - navigate forward = backStack.add(route)
// - go back          = backStack.removeLastOrNull()
// NavDisplay always shows the last entry and reacts when the list changes.
@Composable
fun ForkDuelNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(HomeRoute)

    // Pops the top screen, but never the last one (Home): an empty back
    // stack would leave NavDisplay with nothing to show.
    val navigateBack: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = navigateBack,
        entryDecorators = listOf(
            // Keeps each screen's rememberSaveable state (e.g. scroll position).
            rememberSaveableStateHolderNavEntryDecorator(),
            // Gives each back stack entry its own ViewModelStore, so a ViewModel
            // lives as long as its screen is on the back stack.
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<HomeRoute> {
                HomeScreen(
                    onChallengeClick = { challenge -> backStack.add(DuelResultRoute(challenge)) },
                    onProfileClick = { backStack.add(ProfileRoute) }
                )
            }
            // `route` is the DuelResultRoute instance on the back stack,
            // so its argument is read directly as a typed property.
            entry<DuelResultRoute> { route ->
                DuelResultScreen(
                    challenge = route.challenge,
                    onBack = navigateBack
                )
            }
            entry<ProfileRoute> {
                ProfileScreen(onBack = navigateBack)
            }
        }
    )
}
