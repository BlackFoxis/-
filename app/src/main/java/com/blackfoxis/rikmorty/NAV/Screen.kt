package com.blackfoxis.rikmorty.NAV

sealed class Screen(val route: String) {
    object Characters : Screen("characters")
    object CharacterDetail : Screen("characterDetail/{characterId}") {
        fun createRoute(id: Int) = "characterDetail/$id"
    }
}