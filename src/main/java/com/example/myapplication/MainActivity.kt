package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var gameMode by remember { mutableStateOf<GameMode?>(null) }

                if (gameMode == null) {
                    GameSelectionScreen { selectedMode ->
                        gameMode = selectedMode
                    }
                } else {
                    ChessScreen(gameMode = gameMode!!, onNavigateBack = { gameMode = null })
                }
            }
        }
    }
}