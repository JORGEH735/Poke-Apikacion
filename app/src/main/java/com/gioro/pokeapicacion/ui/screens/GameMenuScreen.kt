package com.gioro.pokeapicacion.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Star
import com.gioro.pokeapicacion.navigation.Destinations
import com.gioro.pokeapicacion.ui.components.PokedexScaffold

@Composable
fun GamesMenuScreen(
    onBackClick: () -> Unit,
    onPokedleClick: () -> Unit,
    onSilhouetteClick: () -> Unit,
    onAssistantClick: () -> Unit
) {
    PokedexScaffold(
        themeColor = Color(0xFF6C5CE7),
        onBackClick = onBackClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Minigames",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(top = 16.dp)
            )

            Text(
                text = "Test your Pokemon knowledge!",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(32.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                DashboardCard(
                    title = "Pokedle",
                    subtitle = "Guess the daily Pokemon",
                    icon = Icons.Default.Info,
                    colorStart = Color(0xFF6890F0),
                    colorEnd = Color(0xFF305AC9),
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    onClick = onPokedleClick
                )

                DashboardCard(
                    title = "Mystery Zoom",
                    subtitle = "Identify the silhouette",
                    icon = Icons.Default.Star,
                    colorStart = Color(0xFF9F5BBA),
                    colorEnd = Color(0xFF6A3D8A),
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    onClick = onSilhouetteClick
                )

                DashboardCard(
                    title = "Assistant",
                    subtitle = "Ask me anything!",
                    icon = Icons.Default.Star,
                    colorStart = Color(0xFF00B894),
                    colorEnd = Color(0xFF00CEC9),
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    onClick = onAssistantClick
                )
            }
        }
    }
}