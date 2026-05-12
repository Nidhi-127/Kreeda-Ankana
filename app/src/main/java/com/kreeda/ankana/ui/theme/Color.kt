package com.kreeda.ankana.ui.theme

import androidx.compose.ui.graphics.Color

// ── Primary Palette — Electric Purple (matching new design) ───────────────
val ElectricPurple   = Color(0xFF6200EE)
val PurpleLight      = Color(0xFF9C4DFF)
val PurpleDark       = Color(0xFF3700B3)
val PurpleContainer  = Color(0xFFEADDFF)
val OnPurpleContainer = Color(0xFF21005D)

// ── Neon Teal / Secondary ─────────────────────────────────────────────────
val NeonTeal         = Color(0xFF03DAC6)
val TealDark         = Color(0xFF018786)
val TealContainer    = Color(0xFFCCEBEB)

// ── Dark Theme ────────────────────────────────────────────────────────────
val DarkBackground           = Color(0xFF0F0D14)
val DarkSurface              = Color(0xFF1A1626)
val DarkSurfaceContainer     = Color(0xFF231F30)
val DarkSurfaceContainerHigh = Color(0xFF2D2840)
val DarkSurfaceContainerHighest = Color(0xFF38324E)
val DarkOnBackground         = Color(0xFFE8E0F0)
val DarkOnSurface            = Color(0xFFE8E0F0)
val DarkOnSurfaceVariant     = Color(0xFFCBC0D8)
val DarkOutline              = Color(0xFF9A8EAA)
val DarkOutlineVariant       = Color(0xFF3D3550)

// ── Light Theme ───────────────────────────────────────────────────────────
val LightBackground          = Color(0xFFFBF8FF)
val LightSurface             = Color(0xFFFBF8FF)
val LightSurfaceContainer    = Color(0xFFF3EDF7)
val LightSurfaceContainerHigh = Color(0xFFEEE8F4)
val LightSurfaceContainerHighest = Color(0xFFE6E1E5)
val LightOnBackground        = Color(0xFF1C1B1F)
val LightOnSurface           = Color(0xFF1C1B1F)
val LightOnSurfaceVariant    = Color(0xFF49454F)
val LightOutline             = Color(0xFF79747E)
val LightOutlineVariant      = Color(0xFFCAC4D0)

// ── Accent / Semantic Colors ──────────────────────────────────────────────
val CrimsonRed    = Color(0xFFBA1A1A)
val EmeraldGreen  = Color(0xFF43A047)
val GoldenYellow  = Color(0xFFFFD600)

// ── Score / Live ──────────────────────────────────────────────────────────
val ScoreGold = Color(0xFFFFD700)
val LiveRed   = Color(0xFFFF1744)

// Keep legacy aliases so existing code that references OrangePrimary still compiles
val OrangePrimary   = ElectricPurple
val OrangeLight     = PurpleLight
val OrangeDark      = PurpleDark
val OrangeContainer = PurpleContainer
val OnOrangeContainer = OnPurpleContainer
val PurpleAccent    = NeonTeal
