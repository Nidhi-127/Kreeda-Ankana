package com.kreeda.ankana.ui.screens

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kreeda.ankana.data.model.Language
import com.kreeda.ankana.data.model.TeamProfile
import com.kreeda.ankana.ui.components.LanguageToggle
import com.kreeda.ankana.ui.theme.*
import com.kreeda.ankana.viewmodel.KreedaViewModel

@Composable
fun ProfileScreen(
    viewModel: KreedaViewModel,
    onBack: () -> Unit = {},
    onMyBookings: () -> Unit = {},
    onMyChallenges: () -> Unit = {},
    onAiAssist: () -> Unit = {}
) {
    val state by viewModel.profileState.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()
    val isAdmin by viewModel.isAdmin.collectAsState()
    val isKannada = state.language == Language.KANNADA

    var showEditDialog by remember { mutableStateOf(false) }

    // Badge animation on first earn
    if (state.showBadgeAnimation) {
        HeritageBadgeUnlockDialog(
            isKannada = isKannada,
            onDismiss = { viewModel.dismissBadgeAnimation() }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Heritage Badge Hero
        HeritageBadgeHero(
            profile = state.profile,
            hasHeritageBadge = state.hasHeritageBadge,
            isKannada = isKannada,
            onEdit = { showEditDialog = true },
            onLanguageToggle = {
                viewModel.setLanguage(if (it) Language.KANNADA else Language.ENGLISH)
            },
            onBack = onBack
        )

        Spacer(Modifier.height(20.dp))

        // Menu Items — wired to navigation
        ProfileMenuItems(
            isKannada = isKannada,
            onMyBookings   = onMyBookings,
            onMyChallenges = onMyChallenges,
            onHelp         = onAiAssist,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(20.dp))

        // Stats Bento
        StatsBentoSection(
            gamesWon = state.profile?.gamesWon ?: 24,
            arenaRank = state.profile?.arenaRank ?: 8,
            isKannada = isKannada,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(24.dp))

        // App Settings Section
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                if (isKannada) "ಅಪ್ಲಿಕೇಶನ್ ಸೆಟ್ಟಿಂಗ್‌ಗಳು" else "APP SETTINGS",
                style = MaterialTheme.typography.labelLarge.copy(
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(12.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (isDark) "🌙" else "☀️", fontSize = 18.sp)
                        }
                        Text(
                            if (isKannada) "ಡಾರ್ಕ್ ಮೋಡ್" else "Dark Mode",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                    Switch(
                        checked = isDark,
                        onCheckedChange = { viewModel.setDarkTheme(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ElectricPurple,
                            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        
        // Admin Mode Toggle (visible only if logged in as Admin)
        if (isAdmin) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isKannada) "ನಿರ್ವಾಹಕ ಮೋಡ್" else "Admin Mode Active",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // Logout
        OutlinedButton(
            onClick = { viewModel.logout() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
        ) {
            Text(
                if (isKannada) "ಲಾಗ್ ಔಟ್" else "Log Out",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            )
        }

        Spacer(Modifier.height(100.dp))
    }

    if (showEditDialog) {
        EditProfileDialog(
            profile = state.profile,
            isKannada = isKannada,
            onDismiss = { showEditDialog = false },
            onSave = { viewModel.saveProfile(it); showEditDialog = false }
        )
    }
}

@Composable
fun HeritageBadgeHero(
    profile: TeamProfile?,
    hasHeritageBadge: Boolean,
    isKannada: Boolean,
    onEdit: () -> Unit,
    onLanguageToggle: (Boolean) -> Unit,
    onBack: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D0020),
                        Color(0xFF1A003A),
                        Color(0xFF0D0020)
                    )
                )
            )
    ) {
        // Subtle gradient glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(ElectricPurple.copy(alpha = 0.25f), Color.Transparent),
                        radius = 700f
                    )
                )
        )

        // Top bar elements
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 16.dp, start = 16.dp, end = 16.dp),
            contentAlignment = Alignment.TopStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                LanguageToggle(isKannada = isKannada, onToggle = onLanguageToggle)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Badge Icon
            val infiniteTransition = rememberInfiniteTransition(label = "badge")
            val scale by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = if (hasHeritageBadge) 1.05f else 1f,
                animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
                label = "badgePulse"
            )

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(
                        if (hasHeritageBadge)
                            Brush.radialGradient(listOf(NeonTeal, TealDark))
                        else
                            Brush.radialGradient(listOf(Color(0xFF2A2A2A), Color(0xFF1A1A1A)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(if (hasHeritageBadge) "🏅" else "🔒", fontSize = 34.sp)
            }

            Spacer(Modifier.height(10.dp))
            Text(
                if (hasHeritageBadge)
                    (if (isKannada) "ಎಲೈಟ್ ರ್ಯಾಂಕ್" else "Elite Rank")
                else
                    (if (isKannada) "ಅನ್‌ಲಾಕ್ ಮಾಡಿ" else "Keep Playing to Unlock"),
                style = MaterialTheme.typography.labelLarge.copy(
                    color = OrangeContainer,
                    letterSpacing = 2.sp
                )
            )
            Text(
                if (hasHeritageBadge)
                    (if (isKannada) "ಪರಂಪರೆ ಯೋಧ" else "HERITAGE WARRIOR")
                else
                    (if (isKannada) "ಪರಂಪರೆ ಬ್ಯಾಡ್ಜ್" else "HERITAGE BADGE"),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            )
            val joinDateFormatted = remember(profile?.joinedAt) {
                val timestamp = profile?.joinedAt ?: System.currentTimeMillis()
                val sdf = SimpleDateFormat("MMM yyyy", Locale.getDefault())
                sdf.format(Date(timestamp))
            }

            Text(
                profile?.let { "${it.teamName} • ${if (isKannada) "ಸೇರಿದ ತಾರೀಖು" else "Joined"} $joinDateFormatted" }
                    ?: (if (isKannada) "$joinDateFormatted ರಲ್ಲಿ ಸೇರಿದ್ದಾರೆ" else "Joined Village Arena $joinDateFormatted"),
                style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.6f))
            )

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onEdit,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple.copy(alpha = 0.9f)),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("✏️", fontSize = 14.sp)
                    Text(
                        if (isKannada) "ಪ್ರೊಫೈಲ್ ಸಂಪಾದಿಸಿ" else "Edit Profile",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}



@Composable
fun ProfileMenuItems(
    isKannada: Boolean,
    onMyBookings: () -> Unit = {},
    onMyChallenges: () -> Unit = {},
    onHelp: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    data class MenuItem(val icon: String, val label: String, val onClick: () -> Unit)

    val items = listOf(
        MenuItem("📅", if (isKannada) "ನನ್ನ ಬುಕಿಂಗ್‌ಗಳು" else "My Bookings",    onMyBookings),
        MenuItem("🤼", if (isKannada) "ನನ್ನ ಸ್ಪರ್ಧೆಗಳು"   else "My Challenges", onMyChallenges),
        MenuItem("🤖", if (isKannada) "AI ಸಹಾಯ"           else "AI Assistant",   onHelp)
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                onClick = item.onClick
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) { Text(item.icon, fontSize = 20.sp) }
                        Text(
                            item.label,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                    Text("›", fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun StatsBentoSection(
    gamesWon: Int,
    arenaRank: Int,
    isKannada: Boolean,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard(
            label = if (isKannada) "ಗೆದ್ದ ಆಟಗಳು" else "Games Won",
            value = gamesWon.toString(),
            emoji = "🏆",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = if (isKannada) "ಅರೇನಾ ರ್ಯಾಂಕ್" else "Arena Rank",
            value = "#$arenaRank",
            emoji = "⚡",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(label: String, value: String, emoji: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(emoji, fontSize = 24.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
            )
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 34.sp
                )
            )
        }
    }
}

@Composable
fun HeritageBadgeUnlockDialog(isKannada: Boolean, onDismiss: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "unlock")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🏅", fontSize = 56.sp, modifier = Modifier.scale(scale))
                Spacer(Modifier.height(10.dp))
                Text(
                    if (isKannada) "ಪರಂಪರೆ ಬ್ಯಾಡ್ಜ್ ಗಳಿಸಿದ್ದೀರಿ!" else "Heritage Badge Unlocked!",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (isKannada) "5 ಪಂದ್ಯ ಗೆದ್ದಿದ್ದೀರಿ. ನೀವು ಗ್ರಾಮ ಕ್ರೀಡಾ ಪರಂಪರೆಯ ಯೋಧ!" else "You've won 5 matches and earned the Heritage Warrior status!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                ) {
                    Text(if (isKannada) "ಅದ್ಭುತ!" else "Awesome! 🎉", color = Color.White, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun EditProfileDialog(
    profile: TeamProfile?,
    isKannada: Boolean,
    onDismiss: () -> Unit,
    onSave: (TeamProfile) -> Unit
) {
    var teamName by remember { mutableStateOf(profile?.teamName ?: "") }
    var captain by remember { mutableStateOf(profile?.captainName ?: "") }
    var village by remember { mutableStateOf(profile?.villageName ?: "") }
    var sport by remember { mutableStateOf(profile?.sport ?: "CRICKET") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    if (isKannada) "ಪ್ರೊಫೈಲ್ ಸಂಪಾದಿಸಿ" else "EDIT PROFILE",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = teamName, onValueChange = { teamName = it },
                    label = { Text(if (isKannada) "ತಂಡದ ಹೆಸರು" else "Team Name") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = captain, onValueChange = { captain = it },
                    label = { Text(if (isKannada) "ನಾಯಕ" else "Captain Name") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = village, onValueChange = { village = it },
                    label = { Text(if (isKannada) "ಗ್ರಾಮ" else "Village Name") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Text(if (isKannada) "ರದ್ದು" else "Cancel")
                    }
                    Button(
                        onClick = {
                            onSave(
                                TeamProfile(
                                    id = profile?.id ?: 0,
                                    teamName = teamName, captainName = captain,
                                    villageName = village, sport = sport,
                                    gamesWon = profile?.gamesWon ?: 0,
                                    gamesPlayed = profile?.gamesPlayed ?: 0,
                                    arenaRank = profile?.arenaRank ?: 0,
                                    hasHeritageBadge = profile?.hasHeritageBadge ?: false,
                                    badgeEarnedAt = profile?.badgeEarnedAt,
                                    joinedAt = profile?.joinedAt ?: System.currentTimeMillis()
                                )
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        enabled = teamName.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                    ) { Text(if (isKannada) "ಉಳಿಸಿ" else "Save", color = Color.White, fontWeight = FontWeight.Black) }
                }
            }
        }
    }
}

// ===================== PREVIEW =====================
@Preview(showBackground = true, backgroundColor = 0xFF120F0A)
@Composable
fun ProfileScreenDarkPreview() {
    KreedaAnkanaTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            HeritageBadgeHero(profile = null, hasHeritageBadge = true, isKannada = false, onEdit = {}, onLanguageToggle = {})
            Spacer(Modifier.height(20.dp))
            ProfileMenuItems(isKannada = false, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(20.dp))
            StatsBentoSection(gamesWon = 24, arenaRank = 8, isKannada = false, modifier = Modifier.padding(horizontal = 20.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF8F5)
@Composable
fun ProfileScreenLightPreview() {
    KreedaAnkanaTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            HeritageBadgeHero(profile = null, hasHeritageBadge = false, isKannada = true, onEdit = {}, onLanguageToggle = {})
            Spacer(Modifier.height(20.dp))
            StatsBentoSection(gamesWon = 24, arenaRank = 8, isKannada = true, modifier = Modifier.padding(horizontal = 20.dp))
        }
    }
}
