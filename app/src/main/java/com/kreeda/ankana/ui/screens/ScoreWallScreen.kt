package com.kreeda.ankana.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kreeda.ankana.data.model.Language
import com.kreeda.ankana.data.model.MatchResult
import com.kreeda.ankana.ui.theme.*
import com.kreeda.ankana.viewmodel.KreedaViewModel

@Composable
fun ScoreWallScreen(viewModel: KreedaViewModel, onBack: () -> Unit = {}) {
    val state by viewModel.scoreState.collectAsState()
    val language by viewModel.language.collectAsState()
    val isKannada = language == Language.KANNADA

    // Use local mock data if DB is empty
    val displayMatches = if (state.matches.isEmpty()) viewModel.mockMatches else state.matches

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Screen Header
            ScoreWallHeader(isKannada = isKannada, onBack = onBack)

            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Featured Hero Card
                    item {
                        displayMatches.firstOrNull()?.let { featured ->
                            FeaturedMatchCard(match = featured, isKannada = isKannada)
                            Spacer(Modifier.height(8.dp))
                        }
                    }

                    // Section Label
                    item {
                        Text(
                            if (isKannada) "ಗೆಲ್ಲುವ ಗೋಡೆ" else "WALL OF FAME",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    items(displayMatches.drop(1), key = { it.id }) { match ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(250)) + slideInVertically { it / 3 }
                        ) {
                            ScoreCard(match = match, isKannada = isKannada)
                        }
                    }

                    item {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                if (isKannada) "ಆರ್ಕೈವ್ ನೋಡಿ" else "View Archive",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(Modifier.height(80.dp))
                    }
                }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = { viewModel.showPostScoreDialog(true) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp),
            containerColor = ElectricPurple,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            elevation = FloatingActionButtonDefaults.elevation(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🏆", fontSize = 18.sp)
                Text(
                    if (isKannada) "ಸ್ಕೋರ್ ಪೋಸ್ಟ್" else "Post Score",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
            }
        }
    }

    if (state.showPostDialog) {
        PostScoreDialog(
            isKannada = isKannada,
            onDismiss = { viewModel.showPostScoreDialog(false) },
            onPost = { viewModel.postMatchResult(it) }
        )
    }
}

@Composable
fun ScoreWallHeader(isKannada: Boolean, onBack: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ElectricPurple.copy(alpha = 0.07f), Color.Transparent)
                )
            )
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(24.dp).padding(end = 4.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        if (isKannada) "ಆರ್ಕೈವ್ ಪಂದ್ಯಗಳು" else "Archived Matches",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                if (isKannada) "ಸ್ಕೋರ್ ಗೋಡೆ" else "Score Wall",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                if (isKannada) "ಗ್ರಾಮ ವೈಭವದ ಅಧಿಕೃತ ದಾಖಲೆ." else "The definitive record of village glory and hard-fought victories.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun FeaturedMatchCard(match: MatchResult, isKannada: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            OrangePrimary.copy(alpha = 0.12f),
                            MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            if (isKannada) "ವಾರದ ಪಂದ್ಯ" else "Match of the Week",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.sp
                            )
                        )
                        Text(
                            "${com.kreeda.ankana.data.model.Translator.t(match.sport, isKannada)} ${com.kreeda.ankana.data.model.Translator.t(match.matchType, isKannada)}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            com.kreeda.ankana.data.model.Translator.t(match.matchType.uppercase(), isKannada),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Score display
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            com.kreeda.ankana.data.model.Translator.t(match.team1Name, isKannada),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            match.team1Score,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = if (match.winnerTeam == match.team1Name)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurface,
                                fontSize = 48.sp
                            )
                        )
                    }
                    Text(
                        "VS",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            fontSize = 20.sp
                        )
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            com.kreeda.ankana.data.model.Translator.t(match.team2Name, isKannada),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            match.team2Score,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = if (match.winnerTeam == match.team2Name)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurface,
                                fontSize = 48.sp
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(10.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📅 ", fontSize = 14.sp)
                    Text(
                        match.datePlayed,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun ScoreCard(match: MatchResult, isKannada: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        when (match.sport.uppercase()) {
                            "CRICKET" -> "🏏"
                            "KABADDI" -> "🤼"
                            "FOOTBALL" -> "⚽"
                            "VOLLEYBALL" -> "🏐"
                            else -> "🏅"
                        },
                        fontSize = 18.sp
                    )
                    Text(
                        "${com.kreeda.ankana.data.model.Translator.t(match.sport, isKannada)} • ${com.kreeda.ankana.data.model.Translator.t(match.matchType, isKannada)}".uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                    )
                }
                Text(
                    match.datePlayed,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Team 1
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            match.team1Name.take(1),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = if (match.winnerTeam == match.team1Name)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                    Text(
                        com.kreeda.ankana.data.model.Translator.t(match.team1Name, isKannada),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Score
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        match.team1Score,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = if (match.winnerTeam == match.team1Name)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurface,
                            fontSize = 30.sp
                        )
                    )
                    Text("—", color = MaterialTheme.colorScheme.outlineVariant, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Text(
                        match.team2Score,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = if (match.winnerTeam == match.team2Name)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurface,
                            fontSize = 30.sp
                        )
                    )
                }

                // Team 2
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        com.kreeda.ankana.data.model.Translator.t(match.team2Name, isKannada),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            match.team2Name.take(1),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = if (match.winnerTeam == match.team2Name)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            // Winner tag
            if (match.winnerTeam.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(6.dp))
                Text(
                    "${com.kreeda.ankana.data.model.Translator.t(match.winnerTeam, isKannada)} ${if (isKannada) "ಗೆದ್ದಿದ್ದಾರೆ" else "Wins"} 🏆",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
            }
        }
    }
}

@Composable
fun PostScoreDialog(
    isKannada: Boolean,
    onDismiss: () -> Unit,
    onPost: (MatchResult) -> Unit
) {
    var team1 by remember { mutableStateOf("") }
    var team2 by remember { mutableStateOf("") }
    var score1 by remember { mutableStateOf("") }
    var score2 by remember { mutableStateOf("") }
    var sport by remember { mutableStateOf("CRICKET") }
    var winner by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) {
                Text(
                    if (isKannada) "ಸ್ಕೋರ್ ಪೋಸ್ಟ್ ಮಾಡಿ" else "POST MATCH SCORE",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = team1, onValueChange = { team1 = it },
                        label = { Text(if (isKannada) "ತಂಡ 1" else "Team 1") },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = score1, onValueChange = { score1 = it },
                        label = { Text(if (isKannada) "ಸ್ಕೋರ್" else "Score") },
                        modifier = Modifier.weight(0.6f), shape = RoundedCornerShape(12.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = team2, onValueChange = { team2 = it },
                        label = { Text(if (isKannada) "ತಂಡ 2" else "Team 2") },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = score2, onValueChange = { score2 = it },
                        label = { Text(if (isKannada) "ಸ್ಕೋರ್" else "Score") },
                        modifier = Modifier.weight(0.6f), shape = RoundedCornerShape(12.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                val sports = listOf("CRICKET", "KABADDI", "FOOTBALL", "VOLLEYBALL")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(sports) { s ->
                        FilterChip(
                            selected = sport == s, onClick = { sport = s },
                            label = { Text(s, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = winner, onValueChange = { winner = it },
                    label = { Text(if (isKannada) "ಗೆಲ್ಲುವ ತಂಡ" else "Winning Team") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Text(if (isKannada) "ರದ್ದು" else "Cancel")
                    }
                    Button(
                        onClick = {
                            onPost(
                                MatchResult(
                                    team1Name = team1, team2Name = team2,
                                    team1Score = score1, team2Score = score2,
                                    sport = sport, winnerTeam = winner,
                                    datePlayed = "Today", matchType = "Friendly"
                                )
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        enabled = team1.isNotBlank() && team2.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                    ) { Text(if (isKannada) "ಪೋಸ್ಟ್" else "POST", color = Color.White, fontWeight = FontWeight.Black) }
                }
            }
        }
    }
}

// ===================== PREVIEW =====================
@Preview(showBackground = true)
@Composable
fun ScoreWallPreview() {
    KreedaAnkanaTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            ScoreWallHeader(isKannada = false)
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                FeaturedMatchCard(
                    match = MatchResult(
                        team1Name = "North Village", team2Name = "South Creek",
                        team1Score = "42", team2Score = "38",
                        sport = "KABADDI", matchType = "Pro League",
                        winnerTeam = "North Village", datePlayed = "Oct 24, 2024"
                    ),
                    isKannada = false
                )
            }
        }
    }
}
