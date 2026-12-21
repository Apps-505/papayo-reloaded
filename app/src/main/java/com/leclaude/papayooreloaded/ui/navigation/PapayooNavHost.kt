package com.leclaude.papayooreloaded.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.leclaude.papayooreloaded.feature.game.GameRoute
import com.leclaude.papayooreloaded.feature.home.HomeRoute
import com.leclaude.papayooreloaded.feature.newgame.NewGameRoute
import com.leclaude.papayooreloaded.feature.round.RoundEntryRoute
import com.leclaude.papayooreloaded.feature.round.RoundStartRoute
import kotlinx.serialization.Serializable

/** Destinations de l'application. Les noms des propriétés sont ceux lus par les ViewModels. */
@Serializable
data object HomeDestination

@Serializable
data object NewGameDestination

@Serializable
data class GameDestination(val gameId: Long)

@Serializable
data class RoundStartDestination(val gameId: Long)

/** [roundNumber] : manche à corriger ; 0 pour saisir une nouvelle manche. */
@Serializable
data class RoundEntryDestination(val gameId: Long, val roundNumber: Int = 0)

@Composable
fun PapayooNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = HomeDestination, modifier = modifier) {
        composable<HomeDestination> {
            HomeRoute(
                onNewGame = { navController.navigate(NewGameDestination) },
                onOpenGame = { navController.navigate(GameDestination(it)) },
            )
        }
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
}
