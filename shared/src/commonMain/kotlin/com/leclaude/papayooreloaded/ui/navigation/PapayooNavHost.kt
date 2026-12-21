package com.leclaude.papayooreloaded.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.leclaude.papayooreloaded.feature.game.GameRoute
import com.leclaude.papayooreloaded.feature.history.HistoryRoute
import com.leclaude.papayooreloaded.feature.home.HomeRoute
import com.leclaude.papayooreloaded.feature.newgame.NewGameRoute
import com.leclaude.papayooreloaded.feature.players.PlayersRoute
import com.leclaude.papayooreloaded.feature.round.RoundEntryRoute
import com.leclaude.papayooreloaded.feature.round.RoundStartRoute
import com.leclaude.papayooreloaded.feature.stats.PlayerStatsRoute
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.ic_history
import com.leclaude.papayooreloaded.resources.ic_home
import com.leclaude.papayooreloaded.resources.ic_players
import com.leclaude.papayooreloaded.resources.nav_history
import com.leclaude.papayooreloaded.resources.nav_home
import com.leclaude.papayooreloaded.resources.nav_players
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.reflect.KClass

/** Destinations de l'application. Les noms des propriétés sont ceux lus par les ViewModels. */
@Serializable
data object HomeDestination

@Serializable
data object HistoryDestination

@Serializable
data object PlayersDestination

@Serializable
data object NewGameDestination

@Serializable
data class GameDestination(val gameId: Long)

@Serializable
data class RoundStartDestination(val gameId: Long)

/** [roundNumber] : manche à corriger ; 0 pour saisir une nouvelle manche. */
@Serializable
data class RoundEntryDestination(val gameId: Long, val roundNumber: Int = 0)

/** [currentGame] : ouvrir sur l'onglet « Partie en cours ». */
@Serializable
data class PlayerStatsDestination(val playerId: Long, val currentGame: Boolean = false)

/** Onglets de la barre de navigation, affichée sur ces seuls écrans. */
private enum class TopLevel(
    val route: Any,
    val routeClass: KClass<*>,
    val label: StringResource,
    val icon: DrawableResource,
) {
    HOME(HomeDestination, HomeDestination::class, Res.string.nav_home, Res.drawable.ic_home),
    HISTORY(HistoryDestination, HistoryDestination::class, Res.string.nav_history, Res.drawable.ic_history),
    PLAYERS(PlayersDestination, PlayersDestination::class, Res.string.nav_players, Res.drawable.ic_players),
}

@Composable
fun PapayooNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (TopLevel.entries.any { destination?.hasRoute(it.routeClass) == true }) {
                BottomBar(destination, navController)
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = HomeDestination,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            topLevelScreens(navController)
            gameScreens(navController)
        }
    }
}

@Composable
private fun BottomBar(destination: NavDestination?, navController: NavHostController) {
    NavigationBar {
        TopLevel.entries.forEach { tab ->
            NavigationBarItem(
                selected = destination?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
            )
        }
    }
}

private fun androidx.navigation.NavGraphBuilder.topLevelScreens(navController: NavHostController) {
    composable<HomeDestination> {
        HomeRoute(
            onNewGame = { navController.navigate(NewGameDestination) },
            onOpenGame = { navController.navigate(GameDestination(it)) },
        )
    }
    composable<HistoryDestination> {
        HistoryRoute(onOpenGame = { navController.navigate(GameDestination(it)) })
    }
    composable<PlayersDestination> {
        PlayersRoute(onOpenPlayer = { navController.navigate(PlayerStatsDestination(it.value)) })
    }
    composable<PlayerStatsDestination> {
        PlayerStatsRoute(onBack = { navController.popBackStack() })
    }
}

private fun androidx.navigation.NavGraphBuilder.gameScreens(navController: NavHostController) {
    composable<NewGameDestination> {
        NewGameRoute(
            onBack = { navController.popBackStack() },
            onGameCreated = { gameId ->
                navController.navigate(GameDestination(gameId)) {
                    popUpTo(HomeDestination)
                }
            },
        )
    }
    composable<GameDestination> { entry ->
        val gameId = entry.toRoute<GameDestination>().gameId
        GameRoute(
            onBack = { navController.popBackStack() },
            onNextRound = { navController.navigate(RoundStartDestination(gameId)) },
            onEditRound = { navController.navigate(RoundEntryDestination(gameId, it)) },
            onPlayerStats = { player, inProgress ->
                navController.navigate(PlayerStatsDestination(player.value, currentGame = inProgress))
            },
        )
    }
    composable<RoundStartDestination> { entry ->
        val gameId = entry.toRoute<RoundStartDestination>().gameId
        RoundStartRoute(
            onBack = { navController.popBackStack() },
            onContinue = { navController.navigate(RoundEntryDestination(gameId)) },
        )
    }
    composable<RoundEntryDestination> { entry ->
        val gameId = entry.toRoute<RoundEntryDestination>().gameId
        RoundEntryRoute(
            onBack = { navController.popBackStack() },
            onSaved = { navController.popBackStack(GameDestination(gameId), inclusive = false) },
        )
    }
}
