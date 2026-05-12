package com.kreeda.ankana.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kreeda.ankana.data.model.Language
import com.kreeda.ankana.ui.theme.*
import com.kreeda.ankana.viewmodel.BookingUiState
import com.kreeda.ankana.viewmodel.KreedaViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JTextStyle
import java.util.Locale

@Composable
fun BookingScreen(viewModel: KreedaViewModel, onBack: () -> Unit = {}) {
    val state by viewModel.bookingState.collectAsState()
    val language by viewModel.language.collectAsState()
    val isKannada = language == Language.KANNADA

    // Load booked slots when entering screen
    LaunchedEffect(state.selectedDate) {
        // slots are loaded automatically in ViewModel
    }

    // Snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.successMessage, state.errorMessage) {
        state.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearBookingMessages()
        }
        state.errorMessage?.let {
            snackbarHostState.showSnackbar("❌ $it")
            viewModel.clearBookingMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            BookingFooter(
                state = state,
                isKannada = isKannada,
                onConfirm = { viewModel.confirmBooking() }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero
            BookingHero(isKannada = isKannada, onBack = onBack)

            // Date Picker
            DatePickerRow(
                selectedDate = state.selectedDate,
                isKannada = isKannada,
                onDateSelect = { viewModel.selectBookingDate(it) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(20.dp))

            // Ground Card Banner
            GroundBannerCard(modifier = Modifier.padding(horizontal = 20.dp))

            Spacer(Modifier.height(20.dp))

            // Team Name Input
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = if (isKannada) "ನಿಮ್ಮ ತಂಡ" else "IDENTIFY YOUR SQUAD",
                    style = MaterialTheme.typography.labelLarge.copy(
                        letterSpacing = 2.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.teamName,
                    onValueChange = { viewModel.updateTeamName(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            if (isKannada) "ತಂಡದ ಹೆಸರು ನಮೂದಿಸಿ" else "Enter Team Name",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    },
                    leadingIcon = { Text("👥", fontSize = 20.sp) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                )
            }

            Spacer(Modifier.height(20.dp))

            // Time Slots List
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = if (isKannada) "ಲಭ್ಯ ಸ್ಲಾಟ್‌ಗಳು" else "AVAILABLE SLOTS",
                    style = MaterialTheme.typography.labelLarge.copy(
                        letterSpacing = 2.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.height(12.dp))

                viewModel.timeSlots.forEachIndexed { index, slot ->
                    val isBooked = state.bookedSlots.contains(slot)
                    val isSelected = state.selectedSlot == slot
                    val isClosed = slot == "21:00"
                    val endTime = if (index + 1 < viewModel.timeSlots.size)
                        viewModel.timeSlots[index + 1] else "22:30"
                    val slotLabel = slotLabel(slot, isKannada)

                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(200 + index * 30)) + slideInVertically { it / 2 }
                    ) {
                        SlotListItem(
                            startTime = slot,
                            endTime = endTime,
                            label = slotLabel,
                            isBooked = isBooked,
                            isSelected = isSelected,
                            isClosed = isClosed,
                            isKannada = isKannada,
                            onClick = {
                                if (!isBooked && !isClosed) viewModel.selectSlot(slot)
                            }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(140.dp))
        }
    }
}

@Composable
fun BookingHero(isKannada: Boolean, onBack: () -> Unit = {}) {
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.size(24.dp).padding(end = 4.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    if (isKannada) "ಸ್ಲಾಟ್ ಆಯ್ಕೆಮಾಡಿ" else "Select a Slot",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isKannada) "ಮೈದಾನ ಬುಕಿಂಗ್" else "GROUND BOOKING",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (isKannada) "ಅಂತಿಮ ಗ್ರಾಮ ಶೋಡೌನ್‌ಗಾಗಿ ನಿಮ್ಮ ಅರೇನಾ ಭದ್ರಪಡಿಸಿ." else "Secure your arena for the ultimate village showdown.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DatePickerRow(
    selectedDate: LocalDate,
    isKannada: Boolean,
    onDateSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val dates = (0..6).map { today.plusDays(it.toLong()) }

    Column(modifier = modifier) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (isKannada) "ದಿನಾಂಕ ಆಯ್ಕೆಮಾಡಿ" else "SELECT DATE",
                style = MaterialTheme.typography.labelLarge.copy(
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Text(
                today.format(DateTimeFormatter.ofPattern("MMMM yyyy")).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(dates) { date ->
                val isSelected = date == selectedDate
                DateCell(
                    date = date,
                    isSelected = isSelected,
                    onClick = { onDateSelect(date) }
                )
            }
        }
    }
}

@Composable
fun DateCell(date: LocalDate, isSelected: Boolean, onClick: () -> Unit) {
    val dayName = date.dayOfWeek.getDisplayName(JTextStyle.SHORT, Locale.ENGLISH).uppercase()
    val dayNum = date.dayOfMonth.toString()

    Box(
        modifier = Modifier
            .width(64.dp)
            .height(80.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                width = if (isSelected) 0.dp else 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                dayName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(
                dayNum,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}

@Composable
fun GroundBannerCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF1A4A1A), Color(0xFF2D7A2D)))
            )
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
    ) {
        // Field lines overlay
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.1f)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = ElectricPurple
            ) {
                Text(
                    "Premium Pitch",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Black
                    )
                )
            }
            Text(
                "CENTRAL VILLAGE ARENA",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    color = Color.White
                )
            )
        }
    }
}

@Composable
fun SlotListItem(
    startTime: String,
    endTime: String,
    label: String,
    isBooked: Boolean,
    isSelected: Boolean,
    isClosed: Boolean,
    isKannada: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isBooked || isClosed -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
        isBooked || isClosed -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(enabled = !isBooked && !isClosed, onClick = onClick)
            .padding(16.dp)
            .then(if (isBooked || isClosed) Modifier.graphicsLayer { alpha = 0.5f } else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("🕐", fontSize = 22.sp)
            }
            Column {
                Text(
                    "$startTime - $endTime",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = when {
                        isClosed -> if (isKannada) "ಮುಚ್ಚಿದೆ" else "Closed"
                        isBooked -> if (isKannada) "ಬೇರೆ ತಂಡ ಬುಕ್ ಮಾಡಿದೆ" else "Reserved"
                        else -> label
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
        when {
            isBooked -> Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    if (isKannada) "ತೆಗೆದಿದೆ" else "OCCUPIED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            isClosed -> Text("🔒", fontSize = 18.sp)
            isSelected -> Text("✅", fontSize = 20.sp)
            else -> Text("⭕", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.let { it })
        }
    }
}

fun slotLabel(time: String, isKannada: Boolean): String {
    val hour = time.split(":")[0].toInt()
    return when {
        hour < 9 -> if (isKannada) "ಬೆಳಗಿನ ಆಟ" else "Morning Session"
        hour < 12 -> if (isKannada) "ಮಧ್ಯಾಹ್ನ ಪೂರ್ವ" else "Late Morning"
        hour < 14 -> if (isKannada) "ಮಧ್ಯಾಹ್ನ" else "Midday Clash"
        hour < 17 -> if (isKannada) "ಮಧ್ಯಾಹ್ನ ಮೆಲೆ" else "Afternoon Bout"
        hour < 19 -> if (isKannada) "ಸಂಜೆ ಪ್ರಧಾನ" else "Evening Prime Time"
        hour < 20 -> if (isKannada) "ತಡ ರಾತ್ರಿ" else "Late Night Clash"
        else -> if (isKannada) "ಮಧ್ಯರಾತ್ರಿ" else "Midnight Madness"
    }
}

@Composable
fun BookingFooter(
    state: BookingUiState,
    isKannada: Boolean,
    onConfirm: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !state.isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = if (isKannada) "ಬುಕಿಂಗ್ ದೃಢೀಕರಿಸಿ »" else "Confirm Booking »",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp,
                            color = Color.White
                        )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ===================== PREVIEW =====================
@Preview(showBackground = true)
@Composable
fun BookingScreenPreview() {
    KreedaAnkanaTheme(darkTheme = false) {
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
        }
    }
}
