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
import androidx.compose.foundation.shape.CircleShape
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
import com.kreeda.ankana.data.model.Challenge
import com.kreeda.ankana.data.model.ChallengeReply
import com.kreeda.ankana.data.model.Language
import com.kreeda.ankana.data.model.SportType
import com.kreeda.ankana.ui.components.LiveIndicator
import com.kreeda.ankana.ui.components.SportsBadge
import com.kreeda.ankana.ui.theme.*
import com.kreeda.ankana.viewmodel.ChallengeUiState
import com.kreeda.ankana.viewmodel.KreedaViewModel

@Composable
fun ChallengeBoardScreen(viewModel: KreedaViewModel, onBack: () -> Unit = {}) {
    val state by viewModel.challengeState.collectAsState()
    val language by viewModel.language.collectAsState()
    val isKannada = language == Language.KANNADA

    val filteredChallenges = if (state.selectedFilter == "ALL") {
        state.challenges
    } else {
        state.challenges.filter { it.sport.uppercase() == state.selectedFilter }
    }

    var showReplyDialog by remember { mutableStateOf<Challenge?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header
            ChallengeBoardHeader(
                isKannada = isKannada,
                activeCount = state.challenges.size,
                selectedFilter = state.selectedFilter,
                onFilterSelect = { viewModel.filterChallenges(it) },
                onBack = onBack
            )

            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredChallenges, key = { it.id }) { challenge ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(300)) + slideInVertically { it / 3 }
                        ) {
                            ChallengeCard(
                                challenge = challenge,
                                isKannada = isKannada,
                                onAccept = { viewModel.acceptChallenge(challenge.id, "My Team") },
                                onReply = { showReplyDialog = challenge }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = { viewModel.showPostChallengeDialog(true) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp),
            containerColor = ElectricPurple,
            contentColor = Color.White,
            shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(8.dp)
        ) {
            Text("＋", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White)
        }
    }

    // Post Challenge Dialog
    if (state.showPostDialog) {
        PostChallengeDialog(
            isKannada = isKannada,
            onDismiss = { viewModel.showPostChallengeDialog(false) },
            onPost = { viewModel.postChallenge(it) }
        )
    }

    // Reply Dialog
    showReplyDialog?.let { challenge ->
        ReplyDialog(
            challenge = challenge,
            isKannada = isKannada,
            onDismiss = { showReplyDialog = null },
            onPost = { reply ->
                viewModel.postReply(challenge.id, reply)
                showReplyDialog = null
            }
        )
    }
}

@Composable
fun ChallengeBoardHeader(
    isKannada: Boolean,
    activeCount: Int,
    selectedFilter: String,
    onFilterSelect: (String) -> Unit,
    onBack: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(OrangePrimary.copy(alpha = 0.07f), Color.Transparent)
                )
            )
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = (if (isKannada) "ಸ್ಪರ್ಧೆ " else "CHALLENGE ") + if (isKannada) "ಫಲಕ" else "BOARD",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            SportsBadge("$activeCount ${if (isKannada) "ಸಕ್ರಿಯ" else "ACTIVE"}")
        }
        Spacer(Modifier.height(12.dp))
        val filters = listOf("ALL", "KABADDI", "CRICKET", "FOOTBALL", "VOLLEYBALL")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { onFilterSelect(filter) },
                    label = {
                        Text(
                            filter,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
fun ChallengeCard(
    challenge: Challenge,
    isKannada: Boolean,
    onAccept: () -> Unit,
    onReply: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            when (challenge.sport.uppercase()) {
                                "CRICKET" -> "🏏"
                                "KABADDI" -> "🤼"
                                "FOOTBALL" -> "⚽"
                                "VOLLEYBALL" -> "🏐"
                                else -> "🏅"
                            },
                            fontSize = 24.sp
                        )
                    }
                    Column {
                        Text(
                            com.kreeda.ankana.data.model.Translator.t(challenge.teamName, isKannada),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            com.kreeda.ankana.data.model.Translator.t(challenge.sport.uppercase(), isKannada),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }
                // Status badge
                val statusColor = when (challenge.status) {
                    "OPEN" -> if (challenge.isHighStakes) CrimsonRed else EmeraldGreen
                    "ACCEPTED" -> GoldenYellow
                    else -> MaterialTheme.colorScheme.outline
                }
                val statusLabel = when (challenge.status) {
                    "OPEN" -> if (challenge.isHighStakes) "HIGH STAKES" else "LIVE"
                    "ACCEPTED" -> "MATCHED"
                    else -> "CLOSED"
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (challenge.status == "OPEN") LiveIndicator()
                    SportsBadge(com.kreeda.ankana.data.model.Translator.t(statusLabel, isKannada), color = statusColor)
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                com.kreeda.ankana.data.model.Translator.t(challenge.message, isKannada),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (challenge.groundName.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("📍", fontSize = 12.sp)
                        Text(challenge.groundName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (challenge.playerCount.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("👥", fontSize = 12.sp)
                        Text(challenge.playerCount, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (challenge.status == "OPEN") {
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                    ) {
                        Text(
                            if (isKannada) "ಒಪ್ಪಿಕೊಳ್ಳಿ" else "ACCEPT",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black, color = Color.White)
                        )
                    }
                }
                OutlinedButton(
                    onClick = onReply,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        if (isKannada) "ಪ್ರತ್ಯುತ್ತರಿಸಿ" else "REPLY",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun PostChallengeDialog(
    isKannada: Boolean,
    onDismiss: () -> Unit,
    onPost: (Challenge) -> Unit
) {
    var teamName by remember { mutableStateOf("") }
    var sport by remember { mutableStateOf("CRICKET") }
    var message by remember { mutableStateOf("") }
    var ground by remember { mutableStateOf("") }
    var isHighStakes by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    if (isKannada) "ಸ್ಪರ್ಧೆ ಪೋಸ್ಟ್ ಮಾಡಿ" else "POST A CHALLENGE",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = teamName,
                    onValueChange = { teamName = it },
                    label = { Text(if (isKannada) "ತಂಡದ ಹೆಸರು" else "Team Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(10.dp))
                // Sport selector
                val sports = listOf("CRICKET", "KABADDI", "FOOTBALL", "VOLLEYBALL")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(sports) { s ->
                        FilterChip(
                            selected = sport == s,
                            onClick = { sport = s },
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
                    value = message,
                    onValueChange = { message = it },
                    label = { Text(if (isKannada) "ಸಂದೇಶ" else "Challenge Message") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = ground,
                    onValueChange = { ground = it },
                    label = { Text(if (isKannada) "ಮೈದಾನ" else "Ground Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isHighStakes, onCheckedChange = { isHighStakes = it })
                    Text(if (isKannada) "ಹೆಚ್ಚಿನ ಪಣ" else "High Stakes Match", style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(if (isKannada) "ರದ್ದು" else "Cancel") }
                    Button(
                        onClick = {
                            onPost(
                                Challenge(
                                    teamName = teamName,
                                    sport = sport,
                                    message = message,
                                    groundName = ground,
                                    isHighStakes = isHighStakes
                                )
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        enabled = teamName.isNotBlank() && message.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                    ) { Text(if (isKannada) "ಪೋಸ್ಟ್" else "POST", color = Color.White, fontWeight = FontWeight.Black) }
                }
            }
        }
    }
}

@Composable
fun ReplyDialog(
    challenge: Challenge,
    isKannada: Boolean,
    onDismiss: () -> Unit,
    onPost: (ChallengeReply) -> Unit
) {
    var teamName by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    if (isKannada) "ಪ್ರತ್ಯುತ್ತರ ಕಳುಹಿಸಿ" else "SEND A REPLY",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "to: ${challenge.teamName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = teamName,
                    onValueChange = { teamName = it },
                    label = { Text(if (isKannada) "ನಿಮ್ಮ ತಂಡ" else "Your Team Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text(if (isKannada) "ಸಂದೇಶ" else "Message") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Text(if (isKannada) "ರದ್ದು" else "Cancel")
                    }
                    Button(
                        onClick = { onPost(ChallengeReply(teamName = teamName, message = message)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        enabled = teamName.isNotBlank() && message.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                    ) { Text(if (isKannada) "ಕಳುಹಿಸಿ" else "SEND", color = Color.White, fontWeight = FontWeight.Black) }
                }
            }
        }
    }
}

// ===================== PREVIEW =====================
@Preview(showBackground = true, backgroundColor = 0xFF1C1712)
@Composable
fun ChallengeBoardPreview() {
    KreedaAnkanaTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            ChallengeBoardHeader(
                isKannada = false,
                activeCount = 32,
                selectedFilter = "ALL",
                onFilterSelect = {}
            )
            Spacer(Modifier.height(12.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ChallengeCard(
                    challenge = Challenge(
                        id = "1",
                        teamName = "Team Warriors",
                        sport = "KABADDI",
                        message = "Looking for Kabaddi opponents this Friday at 5 PM.",
                        groundName = "Village Green",
                        playerCount = "7 vs 7",
                        status = "OPEN"
                    ),
                    isKannada = false,
                    onAccept = {},
                    onReply = {}
                )
            }
        }
    }
}
