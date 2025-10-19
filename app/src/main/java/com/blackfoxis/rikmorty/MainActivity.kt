package com.blackfoxis.rikmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraph
import androidx.navigation.compose.rememberNavController
import com.blackfoxis.rikmorty.NAV.NavGraph
import com.blackfoxis.rikmorty.ui.characters.CharactersScreen
import com.blackfoxis.rikmorty.ui.theme.RikMortyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RikMortyTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    //CharactersScreen()
                    val navController = rememberNavController()
                    NavGraph(navController = navController)
                }
            }
        }
    }
}