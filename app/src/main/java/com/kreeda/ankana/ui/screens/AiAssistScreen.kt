package com.kreeda.ankana.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kreeda.ankana.data.model.Language
import com.kreeda.ankana.ui.theme.*
import com.kreeda.ankana.viewmodel.KreedaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val slotSuggestions: List<Pair<String, String>> = emptyList()  // label to time
)

@Composable
fun AiAssistScreen(
    viewModel: KreedaViewModel,
    onBack: () -> Unit = {},
    onBook: () -> Unit = {}
) {
    val language by viewModel.language.collectAsState()
    val isKannada = language == Language.KANNADA
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }

    val suggestions = if (isKannada) listOf(
        "ಸಮೀಪದ ಸ್ಪರ್ಧೆಗಳು", "ಈಗ ಬುಕ್ ಮಾಡಿ", "ಟೂರ್ನಮೆಂಟ್ ಮಾಹಿತಿ", "ಸ್ಲಾಟ್ ದರ"
    ) else listOf(
        "Nearby Challenges", "Quick Booking", "Tournament Info", "Slot Pricing"
    )

    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                text = if (isKannada) "ಶನಿವಾರ ಮೈದಾನ ಯಾವಾಗ ಖಾಲಿ ಇದೆ?" else "When is the ground free this Saturday?",
                isUser = true
            ),
            ChatMessage(
                text = if (isKannada)
                    "ಈ ಶನಿವಾರ ಮುಖ್ಯ ಅರೇನಾದಲ್ಲಿ 2 ಉತ್ತಮ ಸ್ಲಾಟ್‌ಗಳು ಲಭ್ಯ ಇವೆ:"
                else
                    "Checking the village scoreboard for this Saturday… We have 2 prime slots available at the Main Arena:",
                isUser = false,
                slotSuggestions = listOf("Slot 02" to "8:00 AM - 10:00 AM", "Slot 05" to "2:00 PM - 4:00 PM")
            )
        )
    }

    // Typing indicator dots animation
    val infiniteTransition = rememberInfiniteTransition(label = "typing")
    val dot1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse, StartOffset(0)),
        label = "d1"
    )
    val dot2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse, StartOffset(150)),
        label = "d2"
    )
    val dot3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse, StartOffset(300)),
        label = "d3"
    )

    fun sendMessage(text: String = inputText.trim()) {
        if (text.isBlank()) return
        messages.add(ChatMessage(text = text, isUser = true))
        inputText = ""
        isTyping = true
        coroutineScope.launch {
            listState.animateScrollToItem(messages.size - 1)
            delay(1500)
            isTyping = false
            
            // Contextual mock response
            val responseText = if (text.contains("ಮೈದಾನ") || text.contains("ground", ignoreCase = true) || text.contains("book", ignoreCase = true)) {
                if (isKannada) "ಪರಿಶೀಲಿಸುತ್ತಿದ್ದೇನೆ... ಈ ಶನಿವಾರ ಸಂಜೆ 4ಕ್ಕೆ ಒಂದು ಸ್ಲಾಟ್ ಖಾಲಿ ಇದೆ! ಕೂಡಲೇ ಬುಕ್ ಮಾಡಲು ಕೆಳಗಿನ ಬಟನ್ ಒತ್ತಿ."
                else "I've checked the schedule! There's a prime slot available this Saturday at 4:00 PM. You can book it instantly below."
            } else if (text.contains("ಸ್ಪರ್ಧೆ") || text.contains("challenge", ignoreCase = true) || text.contains("opponent", ignoreCase = true)) {
                if (isKannada) "ಹೌದು! 'ಗ್ರಾಮ ವಾರಿಯರ್ಸ್' ತಂಡ ನಿಮ್ಮ ಸವಾಲನ್ನು ಸ್ವೀಕರಿಸಲು ಕಾಯುತ್ತಿದ್ದಾರೆ. ಸವಾಲು ಹಾಕಲು ಸಿದ್ಧರಿದ್ದೀರಾ?"
                else "Ready for a battle? Team 'Village Warriors' is currently active and looking for a challenge! Would you like to send them a request?"
            } else if (text.contains("ದರ") || text.contains("price", ignoreCase = true) || text.contains("cost", ignoreCase = true)) {
                if (isKannada) "ನಮ್ಮ ಪ್ರೀಮಿಯಂ ಟರ್ಫ್ ದರ ಪ್ರತಿ ಸ್ಲಾಟ್‌ಗೆ ₹1200 ಆಗಿದೆ. ಇದರಲ್ಲಿ ಲೈಟ್ಸ್ ಮತ್ತು ನೀರು ಸೇರಿದೆ."
                else "Our premium turf costs ₹1,200 per 90-minute slot. This includes floodlights and drinking water!"
            } else {
                if (isKannada) "ಖಂಡಿತ, ನಾನು ಅದಕ್ಕೆ ಸಹಾಯ ಮಾಡಬಲ್ಲೆ! ಹೆಚ್ಚಿನ ವಿವರಗಳಿಗಾಗಿ ಬುಕಿಂಗ್ ಅಥವಾ ಚಾಲೆಂಜ್ ಬೋರ್ಡ್‌ಗೆ ಭೇಟಿ ನೀಡಿ."
                else "I'm on it! I can help you with that. You can find more details in the Booking or Challenge Board sections."
            }

            messages.add(
                ChatMessage(
                    text = responseText,
                    isUser = false,
                    slotSuggestions = if (text.contains("ground", ignoreCase = true) || text.contains("ಮೈದಾನ")) 
                        listOf("Slot 06" to "4:00 PM - 5:30 PM") else emptyList()
                )
            )
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun runDemoSimulation() {
        coroutineScope.launch {
            val demoText = if (isKannada) "ಸಂಜೆ 6 ಗಂಟೆಗೆ ಮೈದಾನ ಸಿಗುತ್ತದೆಯೇ?" else "Is the ground available at 6 PM?"
            inputText = demoText
            delay(500)
            sendMessage(demoText)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Top App Bar ────────────────────────────────────────────────
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚡", fontSize = 16.sp)
                        }
                        Text(
                            if (isKannada) "AI ಸಹಾಯಕ" else "ASK AI",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Demo Button
                        TextButton(
                            onClick = { runDemoSimulation() },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.tertiary)
                        ) {
                            Text(
                                if (isKannada) "ಡೆಮೊ" else "DEMO ✨",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        // Live indicator
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiary)
                        )
                        Text(
                            "LIVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // ── Chat Content ───────────────────────────────────────────────
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Welcome section
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(MaterialTheme.colorScheme.primary, PurpleDark)
                                    )
                                )
                                .shadow(12.dp, RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚡", fontSize = 40.sp)
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            if (isKannada) "GenAI ಸಹಾಯಕ" else "GenAI ASSISTANT",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (isKannada)
                                "ಮೈದಾನ ಬುಕಿಂಗ್ ಬಗ್ಗೆ ಏನಾದರೂ ಕೇಳಿ."
                            else
                                "Ready for the challenge? Ask me anything about ground bookings or players.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Suggestion chips
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(suggestions) { suggestion ->
                            SuggestionChip(
                                onClick = { inputText = suggestion; sendMessage() },
                                label = {
                                    Text(
                                        suggestion,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                },
                                border = SuggestionChipDefaults.suggestionChipBorder(
                                    enabled = true,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }

                // Chat messages
                items(messages) { message ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(300)) + slideInVertically { it / 3 }
                    ) {
                        ChatBubble(
                            message = message,
                            isKannada = isKannada,
                            onBook = onBook
                        )
                    }
                }

                // Typing indicator
                if (isTyping) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✨", fontSize = 14.sp)
                            }
                            Card(
                                shape = RoundedCornerShape(
                                    topStart = 4.dp, topEnd = 16.dp,
                                    bottomStart = 16.dp, bottomEnd = 16.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(3) { i ->
                                        val alpha = when (i) {
                                            0 -> dot1Alpha; 1 -> dot2Alpha; else -> dot3Alpha
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    MaterialTheme.colorScheme.primary.copy(alpha = alpha)
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }

            // ── Chat Input ─────────────────────────────────────────────────
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Add media button
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.AddCircle,
                            contentDescription = "Add",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Text field
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                if (isKannada) "AI ಸಹಾಯಕನನ್ನು ಕೇಳಿ..." else "Ask AI about ground availability...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = {}) {
                                Icon(
                                    Icons.Filled.Mic,
                                    contentDescription = "Voice",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                        ),
                        maxLines = 3
                    )
                    // Send button
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (inputText.isNotBlank()) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable(enabled = inputText.isNotBlank()) { sendMessage() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (inputText.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage,
    isKannada: Boolean,
    onBook: () -> Unit
) {
    if (message.isUser) {
        // User bubble — right-aligned
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Card(
                modifier = Modifier.widthIn(max = 280.dp),
                shape = RoundedCornerShape(
                    topStart = 16.dp, topEnd = 4.dp,
                    bottomStart = 16.dp, bottomEnd = 16.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = message.text,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }
    } else {
        // AI bubble — left-aligned
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text("✨", fontSize = 14.sp)
            }
            Column(
                modifier = Modifier.widthIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(
                        topStart = 4.dp, topEnd = 16.dp,
                        bottomStart = 16.dp, bottomEnd = 16.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Slot suggestions embedded in AI message
                        if (message.slotSuggestions.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            message.slotSuggestions.forEach { (label, time) ->
                                SlotSuggestionCard(
                                    slotLabel = label,
                                    slotTime = time,
                                    onBook = onBook
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SlotSuggestionCard(
    slotLabel: String,
    slotTime: String,
    onBook: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        slotLabel.takeLast(2),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 16.sp
                        )
                    )
                }
                Column {
                    Text(
                        slotLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        slotTime,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Button(
                onClick = onBook,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    "Book",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }
    }
}
