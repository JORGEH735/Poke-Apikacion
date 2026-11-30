package com.gioro.pokeapicacion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.gioro.pokeapicacion.data.local.UserPreferences
import com.gioro.pokeapicacion.data.local.relation.PopulatedPokemon
import com.gioro.pokeapicacion.ui.components.PokedexScaffold
import com.gioro.pokeapicacion.viewmodel.HomeViewModel
import com.gioro.pokeapicacion.ui.theme.getTypeColor
import java.util.Locale

@Composable
fun PokedexScreen(
    themeColor: Color,
    onPokedexClick: () -> Unit,
    onGamesHubClick: () -> Unit,
    onAddPokemonClick: () -> Unit,
    onThemeChanged: (Int) -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val team by viewModel.team.collectAsState()
    var showEditDialog by remember { mutableStateOf(false) }

    if (showEditDialog) {
        EditProfile(
            onDismiss = { showEditDialog = false },
            onSave = { newColor -> onThemeChanged(newColor) }
        )
    }

    PokedexScaffold(
        themeColor = themeColor,
        onBackClick = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileHeader(onClick = { showEditDialog = true })

            Spacer(modifier = Modifier.height(24.dp))

            TeamSection(
                team = team,
                themeColor = themeColor,
                onAddClick = onAddPokemonClick,
                onRemoveClick = { id -> viewModel.removePokemonFromTeam(id) }
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DashboardCard(
                    title = "Pokédex",
                    subtitle = "Data",
                    icon = Icons.Default.Search,
                    colorStart = Color(0xFFFC6C6C),
                    colorEnd = themeColor,
                    modifier = Modifier.weight(1f),
                    onClick = onPokedexClick
                )

                DashboardCard(
                    title = "Games",
                    subtitle = "Play",
                    icon = Icons.Default.PlayArrow,
                    colorStart = Color(0xFF6C5CE7),
                    colorEnd = Color(0xFF4834D4),
                    modifier = Modifier.weight(1f),
                    onClick = onGamesHubClick
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ProfileHeader(onClick: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { UserPreferences(context) }

    var userName by remember { mutableStateOf(prefs.getUserName()) }
    var userImage by remember { mutableStateOf(prefs.getUserImage()) }

    LaunchedEffect(prefs.getUserName(), prefs.getUserImage()) {
        userName = prefs.getUserName()
        userImage = prefs.getUserImage()
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Welcome back,",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Text(
                text = userName,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )
        }

        Surface(
            modifier = Modifier
                .size(60.dp)
                .clickable { onClick() },
            shape = CircleShape,
            color = Color(0xFFE0E0E0),
            border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
            shadowElevation = 4.dp
        ) {
            if (!userImage.isNullOrEmpty()) {
                AsyncImage(
                    model = userImage,
                    contentDescription = "Profile",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    modifier = Modifier.padding(12.dp),
                    tint = Color.Gray
                )
            }
        }
    }
}

@Composable
fun TeamSection(
    team: List<PopulatedPokemon>,
    themeColor: Color,
    onAddClick: () -> Unit,
    onRemoveClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Team",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Surface(
                    shape = CircleShape,
                    color = themeColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "${team.size}/6",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = themeColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val slots = List(6) { index -> team.getOrNull(index) }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    slots.take(3).forEach { pokemon ->
                        Box(modifier = Modifier.weight(1f)) {
                            TeamSlot(pokemon, themeColor, onAddClick, onRemoveClick)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    slots.drop(3).take(3).forEach { pokemon ->
                        Box(modifier = Modifier.weight(1f)) {
                            TeamSlot(pokemon, themeColor, onAddClick, onRemoveClick)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeamSlot(
    pokemon: PopulatedPokemon?,
    themeColor: Color,
    onAddClick: () -> Unit,
    onRemoveClick: (Int) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog && pokemon != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color.White,
            title = { Text("Release Pokémon?", fontWeight = FontWeight.Bold) },
            text = { Text("Remove ${pokemon.pokemon.name} from team?") },
            confirmButton = {
                Button(
                    onClick = {
                        onRemoveClick(pokemon.pokemon.id)
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = themeColor)
                ) { Text("Release") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", color = Color.Gray) }
            }
        )
    }

    if (pokemon != null) {
        val mainType = pokemon.types.firstOrNull()?.name ?: "normal"
        val typeColor = getTypeColor(mainType)

        Card(
            modifier = Modifier
                .aspectRatio(0.8f)
                .clickable { showDeleteDialog = true },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = typeColor.copy(alpha = 0.2f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    AsyncImage(
                        model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${pokemon.pokemon.id}.png",
                        contentDescription = pokemon.pokemon.name,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        color = typeColor,
                        shape = CircleShape,
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = pokemon.pokemon.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    } else {
        Box(
            modifier = Modifier
                .aspectRatio(0.8f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF7F7F7))
                .border(2.dp, Color(0xFFE0E0E0), RoundedCornerShape(16.dp))
                .clickable { onAddClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                tint = themeColor,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
fun DashboardCard(
    title: String,
    subtitle: String = "",
    icon: ImageVector,
    colorStart: Color,
    colorEnd: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(120.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(colorStart, colorEnd)
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .offset(x = 60.dp, y = 60.dp)
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = CircleShape,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(6.dp)
                    )
                }

                Column {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}