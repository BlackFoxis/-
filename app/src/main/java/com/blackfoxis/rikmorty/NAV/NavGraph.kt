package com.blackfoxis.rikmorty.NAV

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.blackfoxis.rikmorty.ui.characters.CharacterDetailScreen
import com.blackfoxis.rikmorty.ui.characters.CharactersScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Characters.route) {
        composable(Screen.Characters.route) {
            CharactersScreen(navController = navController)
        }
        composable(
            route = Screen.CharacterDetail.route,
            arguments = listOf(navArgument("characterId") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("characterId") ?: 0
            CharacterDetailScreen(characterId = id, onBack = { navController.popBackStack() })
        }
    }
}