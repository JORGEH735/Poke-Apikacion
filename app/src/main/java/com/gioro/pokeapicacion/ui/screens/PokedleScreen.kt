package com.gioro.pokeapicacion.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.gioro.pokeapicacion.ui.components.PokedexScaffold
import com.gioro.pokeapicacion.viewmodel.PokedleAttempt
import com.gioro.pokeapicacion.viewmodel.PokedleViewModel
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PokedleScreen(
    viewModel: PokedleViewModel,
    onBackClick: () -> Unit,
    onGuessClick: () -> Unit
) {
    val attempts by viewModel.guesses.collectAsState()
    val gameWon by viewModel.gameWon.collectAsState()
    val targetPokemon by viewModel.pokedle.collectAsState()

    val lastAttempt = attempts.firstOrNull()

    val attemptCount = attempts.size
    val showAbilities = attemptCount >= 4 && !gameWon
    val showDescription = attemptCount >= 6 && !gameWon
    val showSilhouette = attemptCount >= 9 && !gameWon

    PokedexScaffold(
        themeColor = Color(0xFF6890F0),
        onBackClick = onBackClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Who's that Pokémon?", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text("Guess the daily hidden Pokémon!", fontSize = 14.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(12.dp))

            if (lastAttempt != null && !gameWon) {
                LastGuessDisplay(lastAttempt)
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (targetPokemon != null && !gameWon) {
                if (showSilhouette) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${targetPokemon!!.id}.png",
                            contentDescription = "Silhouette",
                            modifier = Modifier.fillMaxSize().padding(8.dp),
                            colorFilter = ColorFilter.tint(Color.Black)
                        )
                        Text("?", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (showAbilities || showDescription) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFA000), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hints", fontWeight = FontWeight.Bold, color = Color(0xFFFFA000), fontSize = 14.sp)
                            }
                            if (showAbilities) {
                                Text("• Abilities: ${targetPokemon!!.abilities.joinToString(", ")}", fontSize = 11.sp, lineHeight = 14.sp)
                            }
                            if (showDescription) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("• Entry: \"${targetPokemon!!.description}\"", fontSize = 11.sp, fontStyle = FontStyle.Italic, lineHeight = 14.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                AttributeHeader("Type 1", 1.5f)
                AttributeHeader("Type 2", 1.5f)
                AttributeHeader("Hab", 1f)
                AttributeHeader("Color", 1f)
                AttributeHeader("Evol", 0.8f)
                AttributeHeader("He", 1f)
                AttributeHeader("We", 1f)
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(attempts) { attempt ->
                    AttemptRow(attempt)
                }
            }

            if (gameWon && targetPokemon != null) {
                WinnerCard(targetPokemon!!.name, targetPokemon!!.id)
            } else {
                Button(
                    onClick = onGuessClick,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6890F0)),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Make a Guess (${attempts.size})")
                }
            }
        }
    }
}

@Composable
fun LastGuessDisplay(attempt: PokedleAttempt) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Your last guess:",
            fontSize = 12.sp,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(if (attempt.check.name) Color(0xFF4CAF50).copy(alpha = 0.2f) else Color.LightGray.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${attempt.pokemon.pokemon.id}.png",
                contentDescription = null,
                modifier = Modifier.fillMaxSize().padding(8.dp),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = attempt.pokemon.pokemon.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = if (attempt.check.name) Color(0xFF4CAF50) else Color.Black
        )
    }
}


@Composable
fun RowScope.AttributeHeader(text: String, weight: Float) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 1,
        color = Color.Gray
    )
}
@Composable
fun AttemptRow(attempt: PokedleAttempt) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AttributeCell(attempt.pokemon.types.firstOrNull()?.name ?: "-", attempt.check.typeOne, 1.5f)
        AttributeCell(attempt.pokemon.types.getOrNull(1)?.name ?: "-", attempt.check.typeTwo, 1.5f)
        AttributeCell(attempt.pokemon.pokemon.habitat, attempt.check.habitat, 1f)
        AttributeCell(attempt.pokemon.color?.name ?: "-", attempt.check.color, 1f)
        AttributeCell(attempt.pokemon.pokemon.stage_evolution.toString(), attempt.check.evolutionStage, 0.8f)
        AttributeNumberCell(attempt.check.height, 1f)
        AttributeNumberCell(attempt.check.weight, 1f)
    }
}

@Composable
fun RowScope.AttributeCell(text: String, isCorrect: Boolean, weight: Float) {
    Box(
        modifier = Modifier
            .weight(weight)
            .fillMaxHeight()
            .padding(1.dp)
            .background(if (isCorrect) Color(0xFF4CAF50) else Color(0xFFFF5252), RoundedCornerShape(8.dp)), // Esquinas más redondeadas
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.take(4).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }, // Abreviar a 4 letras y capitalizar
            fontSize = 11.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
fun RowScope.AttributeNumberCell(compareResult: Int, weight: Float) {
    val color = if (compareResult == 0) Color(0xFF4CAF50) else Color(0xFFFF5252)
    Box(
        modifier = Modifier
            .weight(weight)
            .fillMaxHeight()
            .padding(1.dp)
            .background(color, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (compareResult == 0) {
            Text("=", color = Color.White, fontWeight = FontWeight.Bold)
        } else {
            Icon(
                imageVector = if (compareResult < 0) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun WinnerCard(name: String, id: Int) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50)),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            AsyncImage(
                model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${id}.png",
                contentDescription = null,
                modifier = Modifier.size(70.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("It was ${name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Great job! See you tomorrow.", color = Color.White, fontSize = 14.sp)
            }
        }
    }
}