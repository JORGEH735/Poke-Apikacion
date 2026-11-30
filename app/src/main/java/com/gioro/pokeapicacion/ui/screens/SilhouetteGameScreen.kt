package com.gioro.pokeapicacion.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.gioro.pokeapicacion.ui.components.PokedexScaffold
import com.gioro.pokeapicacion.viewmodel.SilhouetteViewModel
import java.util.Locale

@Composable
fun SilhouetteGameScreen(
    viewModel: SilhouetteViewModel,
    onBackClick: () -> Unit
) {
    val pokemon by viewModel.currentPokemon.collectAsState()
    val zoomLevel by viewModel.zoomLevel.collectAsState()
    val isWon by viewModel.isWon.collectAsState()
    val attempts by viewModel.attempts.collectAsState()
    val allNames by viewModel.allPokemonNames.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val animatedZoom by animateFloatAsState(targetValue = zoomLevel, label = "zoom")

    val filteredNames = remember(searchQuery, allNames) {
        if (searchQuery.isEmpty()) emptyList()
        else allNames.filter { it.contains(searchQuery, ignoreCase = true) }.take(5)
    }

    PokedexScaffold(
        themeColor = Color(0xFF9F5BBA),
        onBackClick = onBackClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Mystery Zoom",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "Guess the Pokémon from the silhouette!",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(8.dp, Color(0xFF9F5BBA), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (pokemon != null) {
                    AsyncImage(
                        model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${pokemon!!.pokemon.id}.png",
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                            .graphicsLayer(
                                scaleX = animatedZoom,
                                scaleY = animatedZoom
                            ),
                        contentScale = ContentScale.Fit,
                        colorFilter = if (isWon) null else ColorFilter.tint(Color.Black)
                    )
                } else {
                    CircularProgressIndicator(color = Color(0xFF9F5BBA))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (isWon) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Correct!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                    Text(
                        text = "It's ${pokemon?.pokemon?.name?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}",
                        fontSize = 20.sp,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            viewModel.loadNewGame()
                            searchQuery = ""
                            isSearching = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9F5BBA))
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Play Again")
                    }
                }
            } else {

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            isSearching = true
                        },
                        label = { Text("Search Pokémon...") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF9F5BBA),
                            focusedLabelColor = Color(0xFF221026)
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        AnimatedVisibility(
                            visible = isSearching && filteredNames.isNotEmpty(),
                            modifier = Modifier.padding(top = 60.dp)
                        ) {
                            Card(
                                elevation = CardDefaults.cardElevation(8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                                    items(filteredNames) { name ->
                                        Text(
                                            text = name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.checkGuess(name)
                                                    searchQuery = ""
                                                    isSearching = false
                                                    focusManager.clearFocus()
                                                }
                                                .padding(16.dp)
                                        )
                                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }

                if (attempts > 0) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Wrong guesses: $attempts (Zooming out...)",
                        color = Color.Red,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}