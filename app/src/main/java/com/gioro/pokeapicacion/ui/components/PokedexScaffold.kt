package com.gioro.pokeapicacion.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PokedexScaffold(
    themeColor: Color,
    onBackClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val borderColor = themeColor.alpha

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(themeColor)
            .systemBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, top = 24.dp, bottom = 20.dp, end = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(3.dp, Color.White, CircleShape)
                    .padding(4.dp)
                    .then(
                        if (onBackClick != null) {
                            Modifier.clickable { onBackClick() }
                        } else Modifier
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF3B99FE), Color(0xFF0D559F))
                            )
                        )
                )

                if (onBackClick != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))
            Spacer(modifier = Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PokedexLight(Color(0xFFCC0000))
                PokedexLight(Color(0xFFFFDE00))
                PokedexLight(Color(0xFF32CD32))
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 8.dp, topStart = 8.dp, topEnd = 8.dp),
            color = Color(0xFFDEDEDE),
            shadowElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(4.dp, Color(borderColor.compareTo(themeColor.alpha)))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFF2F2F7)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
fun PokedexLight(color: Color) {
    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, Color.Black.copy(alpha = 0.2f), CircleShape)
            .shadow(2.dp, CircleShape)
    )
}