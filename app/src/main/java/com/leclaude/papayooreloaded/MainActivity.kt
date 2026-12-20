package com.leclaude.papayooreloaded

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.leclaude.papayooreloaded.ui.HomeScreen
import com.leclaude.papayooreloaded.ui.theme.PapayooTheme

/** Point d'entrée unique de l'application. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PapayooTheme {
                HomeScreen()
            }
        }
    }
}
