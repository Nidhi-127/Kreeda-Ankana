package com.kreeda.ankana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kreeda.ankana.data.model.*
import com.kreeda.ankana.ui.navigation.KreedaNavHost
import com.kreeda.ankana.ui.screens.*
import com.kreeda.ankana.ui.theme.*
import com.kreeda.ankana.viewmodel.HomeUiState
import com.kreeda.ankana.viewmodel.KreedaViewModel
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display (content behind status + nav bars)
        enableEdgeToEdge()

        setContent {
            val viewModel: KreedaViewModel = viewModel()
            val isDark by viewModel.isDarkTheme.collectAsState()
            val isLoggedIn by viewModel.isLoggedIn.collectAsState()

            KreedaAnkanaTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (isLoggedIn) {
                        KreedaNavHost(viewModel = viewModel)
                    } else {
                        LoginScreen(
                            viewModel = viewModel,
                            onLoginSuccess = { /* State is handled in ViewModel */ }
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
//  APP-LEVEL PREVIEWS
// ─────────────────────────────────────────────────────────────────

/** Full dark-theme app shell preview */
@Preview(
    name = "App – Dark Theme",
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_6,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppDarkPreview() {
    KreedaAnkanaTheme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
            ) {
                HomeHeader(isKannada = false, state = HomeUiState(selectedDate = LocalDate.now()))
                Spacer(Modifier.height(12.dp))
                LiveStatusCard(
                    bookings = emptyList(),
                    isKannada = false,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(16.dp))
                ConditionsRow(isKannada = false, modifier = Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(16.dp))
                ArenaBanner(isKannada = false, modifier = Modifier.padding(horizontal = 20.dp))
            }
        }
    }
}

/** Full light-theme app shell preview */
@Preview(
    name = "App – Light Theme",
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_6,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun AppLightPreview() {
    KreedaAnkanaTheme(darkTheme = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
            ) {
                HomeHeader(isKannada = false, state = HomeUiState(selectedDate = LocalDate.now()))
                Spacer(Modifier.height(12.dp))
                LiveStatusCard(
                    bookings = emptyList(),
                    isKannada = false,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(16.dp))
                ConditionsRow(isKannada = false, modifier = Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(16.dp))
                ArenaBanner(isKannada = false, modifier = Modifier.padding(horizontal = 20.dp))
            }
        }
    }
}

/** Kannada language variant preview */
@Preview(
    name = "App – Kannada / Dark",
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_6,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppKannadaPreview() {
    KreedaAnkanaTheme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
            ) {
                HomeHeader(isKannada = true, state = HomeUiState(selectedDate = LocalDate.now()))
                Spacer(Modifier.height(12.dp))
                LiveStatusCard(
                    bookings = emptyList(),
                    isKannada = true,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(16.dp))
                ConditionsRow(isKannada = true, modifier = Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(16.dp))
                ArenaBanner(isKannada = true, modifier = Modifier.padding(horizontal = 20.dp))
            }
        }
    }
}

/** Score Wall screen – light theme */
@Preview(
    name = "Score Wall – Light",
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_6
)
@Composable
private fun ScoreWallActivityPreview() {
    KreedaAnkanaTheme(darkTheme = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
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
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ScoreCard(
                        match = MatchResult(
                            team1Name = "East Side", team2Name = "West End",
                            team1Score = "3", team2Score = "0",
                            sport = "FOOTBALL", matchType = "Local Derby",
                            winnerTeam = "East Side", datePlayed = "Oct 22"
                        ),
                        isKannada = false
                    )
                    ScoreCard(
                        match = MatchResult(
                            team1Name = "Riverbend", team2Name = "Hilltop",
                            team1Score = "112", team2Score = "115",
                            sport = "CRICKET", matchType = "Friendly",
                            winnerTeam = "Hilltop", datePlayed = "Yesterday"
                        ),
                        isKannada = false
                    )
                }
            }
        }
    }
}

/** Challenge Board card preview – dark theme */
@Preview(
    name = "Challenge Card – Dark",
    showBackground = true,
    backgroundColor = 0xFF1C1712,
    widthDp = 400
)
@Composable
private fun ChallengeCardActivityPreview() {
    KreedaAnkanaTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChallengeCard(
                challenge = Challenge(
                    id = "1",
                    teamName = "Team Warriors",
                    villageName = "Dharwad",
                    sport = "KABADDI",
                    message = "Looking for Kabaddi opponents this Friday at 5 PM. Village Green Sector 4. High stakes, local glory.",
                    groundName = "Village Green Sector 4",
                    playerCount = "7 vs 7",
                    status = "OPEN",
                    isHighStakes = true
                ),
                isKannada = false,
                onAccept = {},
                onReply = {}
            )
            ChallengeCard(
                challenge = Challenge(
                    id = "2",
                    teamName = "The Boundary Riders",
                    villageName = "Hubli",
                    sport = "CRICKET",
                    message = "Friendly T20 match invitation. Sunday, 8:00 AM. Who's up for a challenge?",
                    groundName = "Dusty Arena Main",
                    playerCount = "11 Players",
                    status = "ACCEPTED"
                ),
                isKannada = false,
                onAccept = {},
                onReply = {}
            )
        }
    }
}

/** Profile screen – Heritage Badge earned, dark theme */
@Preview(
    name = "Profile – Badge Earned / Dark",
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_6,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ProfileActivityPreview() {
    KreedaAnkanaTheme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
            ) {
                HeritageBadgeHero(
                    profile = null,
                    hasHeritageBadge = true,
                    isKannada = false,
                    onEdit = {},
                    onLanguageToggle = {}
                )
                Spacer(Modifier.height(16.dp))
                ProfileMenuItems(
                    isKannada = false,
                    onMyBookings = {},
                    onMyChallenges = {},
                    onHelp = {},
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(16.dp))
                StatsBentoSection(
                    gamesWon = 24,
                    arenaRank = 8,
                    isKannada = false,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

/** Booking screen slots preview – light theme */
@Preview(
    name = "Booking Slots – Light",
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_6,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun BookingActivityPreview() {
    KreedaAnkanaTheme(darkTheme = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
            ) {
                BookingHero(isKannada = false)
                DatePickerRow(
                    selectedDate = LocalDate.now(),
                    isKannada = false,
                    onDateSelect = {},
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(16.dp))
                GroundBannerCard(modifier = Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("06:00" to false, "07:30" to true, "09:00" to false).forEach { (slot, booked) ->
                        val idx = listOf("06:00", "07:30", "09:00").indexOf(slot)
                        SlotListItem(
                            startTime = slot,
                            endTime = listOf("07:30", "09:00", "10:30")[idx],
                            label = slotLabel(slot, false),
                            isBooked = booked,
                            isSelected = slot == "06:00",
                            isClosed = false,
                            isKannada = false,
                            onClick = {}
                        )
                    }
                }
            }
        }
    }
}

/** AI Assistant screen preview */
@Preview(
    name = "AI Assistant",
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_6
)
@Composable
private fun AiAssistPreview() {
    KreedaAnkanaTheme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(MaterialTheme.colorScheme.background, ElectricPurple.copy(alpha = 0.05f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text("⚡", fontSize = 48.sp)
                    Text(
                        "GenAI ASSISTANT",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        "Ask me anything about ground bookings,\nfinding opponents, or tournament rules.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {},
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                    ) {
                        Text("Start Chatting", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
