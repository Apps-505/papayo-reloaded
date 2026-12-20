package com.leclaude.papayooreloaded.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.leclaude.papayooreloaded.feature.home.HomeRoute
import com.leclaude.papayooreloaded.feature.newgame.NewGameRoute
import kotlinx.serialization.Serializable

/** Destinations de l'application. */
@Serializable
data object HomeDestination

@Serializable
data object NewGameDestination

@Composable
fun PapayooNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = HomeDestination, modifier = modifier) {
        composable<HomeDestination> {
            HomeRoute(onNewGame = { navController.navigate(NewGameDestination) })
        }
        composable<NewGameDestination> {
            NewGameRoute(
                onBack = { navController.popBackStack() },
                // L'écran de la partie arrive au lot suivant : retour à l'accueil, qui affiche la partie en cours.
                onGameCreated = { navController.popBackStack(HomeDestination, inclusive = false) },
            )
        }
    }
}
