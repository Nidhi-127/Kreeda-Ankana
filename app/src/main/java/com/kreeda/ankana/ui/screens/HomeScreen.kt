package com.kreeda.ankana.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kreeda.ankana.data.model.Booking
import com.kreeda.ankana.data.model.Language
import com.kreeda.ankana.data.model.SlotStatus
import com.kreeda.ankana.ui.components.LiveIndicator
import com.kreeda.ankana.ui.components.SectionHeader
import com.kreeda.ankana.ui.components.SportIcon
import com.kreeda.ankana.ui.theme.*
import com.kreeda.ankana.viewmodel.HomeUiState
import com.kreeda.ankana.viewmodel.KreedaViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JTextStyle
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: KreedaViewModel,
    onBookSlot: () -> Unit,
    onBack: () -> Unit = {}
) {
    val state by viewModel.homeState.collectAsState()
    val language by viewModel.language.collectAsState()
    val isKannada = language == Language.KANNADA

    val timeSlots = viewModel.timeSlots
    val bookedStarts = state.bookings.map { it.startTime }.toSet()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header
            HomeHeader(
                isKannada = isKannada,
                state = state,
                onBack = onBack,
                onLanguageToggle = { viewModel.setLanguage(if (it) Language.KANNADA else Language.ENGLISH) }
            )

            // Live Status Card
            LiveStatusCard(
                bookings = state.bookings,
                isKannada = isKannada,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(24.dp))

            // Time Slots Grid
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isKannada) "ಸಮಯ ಸ್ಲಾಟ್‌ಗಳು" else "Time Slots",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    // Legend
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(2.dp)))
                        Text(if (isKannada) "ಲಭ್ಯ" else "Free", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(4.dp))
                        Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(MaterialTheme.colorScheme.primary))
                        Text(if (isKannada) "ಬುಕ್ಡ್" else "Booked", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(12.dp))

                // Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(12.dp)
                ) {
                    items(timeSlots) { slot ->
                        val slotIndex = timeSlots.indexOf(slot)
                        val isBooked = bookedStarts.contains(slot)
                        val isClosed = slotIndex == timeSlots.size - 1
                        TimeSlotCell(
                            time = slot,
                            isBooked = isBooked,
                            isClosed = isClosed,
                            isKannada = isKannada,
                            onClick = if (!isBooked && !isClosed) onBookSlot else ({})
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Weather / Conditions Row
            ConditionsRow(
                isKannada = isKannada,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(24.dp))

            // Arena Banner
            ArenaBanner(isKannada = isKannada, modifier = Modifier.padding(horizontal = 20.dp))

            Spacer(Modifier.height(100.dp))
        }

        // FAB
        FloatingActionButton(
            onClick = onBookSlot,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp),
            containerColor = ElectricPurple,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            elevation = FloatingActionButtonDefaults.elevation(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("＋", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text(
                    if (isKannada) "ಬುಕ್ ಮಾಡಿ" else "Book Now",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
            }
        }
    }
}

@Composable
fun HomeHeader(
    isKannada: Boolean,
    state: HomeUiState,
    onBack: () -> Unit = {},
    onLanguageToggle: (Boolean) -> Unit = {}
) {
    val dateLabel = state.selectedDate.format(DateTimeFormatter.ofPattern("MMM dd")).uppercase()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ElectricPurple.copy(alpha = 0.08f), Color.Transparent)
                )
            )
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(24.dp).padding(end = 4.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = if (isKannada) "ಮೈದಾನ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್" else "Ground Dashboard",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = MaterialTheme.colorScheme.secondary,
                            letterSpacing = 2.sp
                        )
                    )
                }
                // Quick language toggle for demo
                Box(modifier = Modifier.scale(0.85f)) {
                    com.kreeda.ankana.ui.components.LanguageToggle(
                        isKannada = isKannada,
                        onToggle = onLanguageToggle
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = if (isKannada) "ಇಂದಿನ ವೇಳಾಪಟ್ಟಿ" else "Today's\nSchedule",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        dateLabel,
                        style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Text(
                        "Village Arena 01",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }
    }
}

@Composable
fun LiveStatusCard(
    bookings: List<Booking>,
    isKannada: Boolean,
    modifier: Modifier = Modifier
) {
    val activeBooking = bookings.firstOrNull()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🏏", fontSize = 22.sp)
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LiveIndicator()
                        Text(
                            if (isKannada) "ಲೈವ್ ಸ್ಥಿತಿ" else "Live Status",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Text(
                        com.kreeda.ankana.data.model.Translator.t(activeBooking?.teamName ?: "Team Ravens", isKannada),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        "${com.kreeda.ankana.data.model.Translator.t("Cricket", isKannada)} • 04:00 PM – 06:00 PM",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "124",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 36.sp
                    )
                )
                Column(horizontalAlignment = Alignment.Start, modifier = Modifier.padding(bottom = 6.dp)) {
                    Text(
                        com.kreeda.ankana.data.model.Translator.t("RUNS", isKannada),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                    Text(
                        "(15.2 ${com.kreeda.ankana.data.model.Translator.t("OV", isKannada)})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 9.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun TimeSlotCell(
    time: String,
    isBooked: Boolean,
    isClosed: Boolean,
    isKannada: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isClosed -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        isBooked -> MaterialTheme.colorScheme.primary
        else -> Color.Transparent
    }
    val borderColor = when {
        isClosed -> MaterialTheme.colorScheme.outlineVariant
        isBooked -> Color.Transparent
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val textColor = when {
        isClosed -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        isBooked -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }
    val statusText = when {
        isClosed -> if (isKannada) "ಮುಚ್ಚಿದೆ" else "Closed"
        isBooked -> if (isKannada) "ಬುಕ್ಡ್" else "Booked"
        else -> if (isKannada) "ಲಭ್ಯ" else "Free"
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(enabled = !isBooked && !isClosed, onClick = onClick)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = time,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    fontSize = 13.sp
                )
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = textColor.copy(alpha = 0.8f),
                    fontSize = 8.sp
                )
            )
        }
    }
}

@Composable
fun ConditionsRow(isKannada: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ConditionChip(
            icon = "☀️",
            label = if (isKannada) "ಪರಿಸ್ಥಿತಿಗಳು" else "Conditions",
            value = if (isKannada) "ಉತ್ತಮ ಆಟ" else "Optimal Play",
            modifier = Modifier.weight(1f)
        )
        ConditionChip(
            icon = "💧",
            label = if (isKannada) "ಪಿಚ್ ತಯಾರಿ" else "Pitch Prep",
            value = if (isKannada) "ಗಟ್ಟಿ ಮೇಲ್ಮೈ" else "Hard Surface",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ConditionChip(
    icon: String,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(icon, fontSize = 22.sp)
            Column {
                Text(
                    label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                )
                Text(
                    value,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }
    }
}

@Composable
fun ArenaBanner(isKannada: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        PurpleDark,
                        ElectricPurple,
                        PurpleLight
                    )
                )
            )
    ) {
        // Pattern overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.2f))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "🏟️ ${com.kreeda.ankana.data.model.Translator.t("VILLAGE ARENA MAIN", isKannada)}",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Black)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    com.kreeda.ankana.data.model.Translator.t("Premium Turf • ICC Standard", isKannada),
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f))
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                ) {
                    Text(
                        com.kreeda.ankana.data.model.Translator.t("View Specs", isKannada),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

// ===================== PREVIEW =====================
@Preview(showBackground = true, backgroundColor = 0xFF120F0A)
@Composable
fun HomeScreenPreview() {
    KreedaAnkanaTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            HomeHeader(isKannada = false, state = HomeUiState(selectedDate = LocalDate.now()))
            LiveStatusCard(bookings = emptyList(), isKannada = false, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(16.dp))
            ConditionsRow(isKannada = false, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(16.dp))
            ArenaBanner(isKannada = false, modifier = Modifier.padding(horizontal = 20.dp))
        }
    }
}
