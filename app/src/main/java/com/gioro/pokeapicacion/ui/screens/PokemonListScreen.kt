package com.gioro.pokeapicacion.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.gioro.pokeapicacion.data.local.relation.PopulatedPokemon
import com.gioro.pokeapicacion.ui.components.PokedexScaffold
import com.gioro.pokeapicacion.viewmodel.PokemonViewModel
import com.gioro.pokeapicacion.ui.theme.getTypeColor
import java.util.Locale

@Composable
fun PokemonListScreen(
    themeColor: Color,
    onBackClick: () -> Unit,
    viewModel: PokemonViewModel = viewModel(),
    onPokemonClick: (Int) -> Unit
) {
    val pokemonList by viewModel.pokemonList.collectAsState()
    val pokemonTypes by viewModel.pokemonTypes.collectAsState()


    var searchText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<String?>(null) }

    val filteredList = remember(pokemonList, searchText, selectedType) {
        pokemonList.filter { populated ->
            val matchesName = populated.pokemon.name.contains(searchText, ignoreCase = true) ||
                    populated.pokemon.id.toString().contains(searchText)
            val matchesType = selectedType == null ||
                    populated.types.any { it.name.equals(selectedType, ignoreCase = true) }

            matchesName && matchesType
        }
    }

    val focusManager = LocalFocusManager.current

    PokedexScaffold(
        themeColor = themeColor,
        onBackClick = onBackClick
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.padding(16.dp)) {
                SearchBarCustom(
                    themeColor = themeColor,
                    searchText = searchText,
                    onSearchChange = { searchText = it },
                    onClear = {
                        searchText = ""
                        focusManager.clearFocus()
                    }
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                items(pokemonTypes) { type ->
                    val isSelected = selectedType == type
                    val typeColor = getTypeColor(type)

                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedType = if (isSelected) null else type },
                        label = {
                            Text(
                                type,
                                color = if (isSelected) Color.White else Color.Black,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = typeColor,
                            containerColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) typeColor else Color.Gray.copy(alpha = 0.5f)
                        ),
                        shape = CircleShape
                    )
                }
            }

            if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No Pokémon found...", color = Color.Gray)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredList, key = { it.pokemon.id }) { pokemon ->
                        AnimatedPokemonItem(
                            pokemon = pokemon,
                            onClick = { onPokemonClick(pokemon.pokemon.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBarCustom(
    themeColor: Color,
    searchText: String,
    onSearchChange: (String) -> Unit,
    onClear: () -> Unit
) {
    OutlinedTextField(
        value = searchText,
        onValueChange = onSearchChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        placeholder = { Text("Search Pokémon...", color = Color.Gray) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
        trailingIcon = {
            if (searchText.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = themeColor,
            unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
    )
}

@Composable
fun AnimatedPokemonItem(pokemon: PopulatedPokemon, onClick: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = spring(stiffness = Spring.StiffnessLow)
        ) { 50 } + fadeIn()
    ) {
        PokemonItem(pokemon, onClick)
    }
}

@Composable
fun PokemonItem(pokemon: PopulatedPokemon, onClick: () -> Unit) {
    val isLoaded = pokemon.types.isNotEmpty()
    val mainType = pokemon.types.firstOrNull()?.name?.lowercase(Locale.ROOT) ?: "normal"
    val mainColor = getTypeColor(mainType)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = mainColor.copy(alpha = 0.5f))
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLoaded) mainColor.copy(alpha = 0.15f) else Color(0xFFF5F5F5)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (isLoaded) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 20.dp, y = 20.dp)
                        .clip(CircleShape)
                        .background(mainColor.copy(alpha = 0.15f))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = pokemon.pokemon.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "#${pokemon.pokemon.id.toString().padStart(3, '0')}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black.copy(alpha = 0.4f),
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${pokemon.pokemon.id}.png",
                        contentDescription = pokemon.pokemon.name,
                        modifier = Modifier.fillMaxHeight(0.9f),
                        contentScale = ContentScale.Fit
                    )
                }

                if (isLoaded) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        pokemon.types.take(2).forEach { type ->
                            val typeColor = getTypeColor(type.name)
                            Surface(
                                color = typeColor,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = type.name.replaceFirstChar { it.titlecase() },
                                    fontSize = 9.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}