package com.example.myapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class GameMode { PVP, PVC }

@Composable
fun GameSelectionScreen(onModeSelected: (GameMode) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Welcome to Chess", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { onModeSelected(GameMode.PVP) }) {
            Text("Player vs Player", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onModeSelected(GameMode.PVC) }) {
            Text("Player vs Computer", fontSize = 18.sp)
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Text("Created by: Nguyễn Doãn Đức Mạnh", color = Color.Gray)
        Text("Class: PM27.18", color = Color.Gray)
        Text("MSV: 2722241475", color = Color.Gray)
    }
}