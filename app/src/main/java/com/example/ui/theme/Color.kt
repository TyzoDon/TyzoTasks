package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.NoteTone

// Light Mode — "Paper Ivory" Editorial Palette
val LightBackground = Color(0xFFF8F6F1)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEFECE4)
val LightSurfaceContainerLow = Color(0xFFF3F0E9)
val LightSurfaceContainer = Color(0xFFECE8DF)
val LightSurfaceContainerHigh = Color(0xFFE4DFD5)
val LightPrimary = Color(0xFF223B8F)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFDCE2FF)
val LightOnPrimaryContainer = Color(0xFF0E1E59)
val LightSecondary = Color(0xFFD97706)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFEF3C7)
val LightOnSecondaryContainer = Color(0xFF78350F)
val LightTertiary = Color(0xFF15803D)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFDCFCE7)
val LightOnTertiaryContainer = Color(0xFF14532D)
val LightOnBackground = Color(0xFF16181D)
val LightOnSurface = Color(0xFF16181D)
val LightOnSurfaceVariant = Color(0xFF5A6070)
val LightOutline = Color(0xFFC8C2B6)
val LightOutlineVariant = Color(0xFFE3DDD1)
val LightError = Color(0xFFDC2626)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFEE2E2)
val LightOnErrorContainer = Color(0xFF7F1D1D)

// Dark Mode — "Obsidian Ink" Editorial Palette
val DarkBackground = Color(0xFF0E1117)
val DarkSurface = Color(0xFF161B24)
val DarkSurfaceVariant = Color(0xFF202736)
val DarkSurfaceContainerLow = Color(0xFF131720)
val DarkSurfaceContainer = Color(0xFF1B212D)
val DarkSurfaceContainerHigh = Color(0xFF242B3A)
val DarkPrimary = Color(0xFF8CA4FF)
val DarkOnPrimary = Color(0xFF0B194D)
val DarkPrimaryContainer = Color(0xFF1E3278)
val DarkOnPrimaryContainer = Color(0xFFDCE2FF)
val DarkSecondary = Color(0xFFFBBF24)
val DarkOnSecondary = Color(0xFF451A03)
val DarkSecondaryContainer = Color(0xFF5C3806)
val DarkOnSecondaryContainer = Color(0xFFFDE68A)
val DarkTertiary = Color(0xFF4ADE80)
val DarkOnTertiary = Color(0xFF052E16)
val DarkTertiaryContainer = Color(0xFF14532D)
val DarkOnTertiaryContainer = Color(0xFFDCFCE7)
val DarkOnBackground = Color(0xFFF1F3F9)
val DarkOnSurface = Color(0xFFF1F3F9)
val DarkOnSurfaceVariant = Color(0xFF9CA3B4)
val DarkOutline = Color(0xFF3B4457)
val DarkOutlineVariant = Color(0xFF283042)
val DarkError = Color(0xFFF87171)
val DarkOnError = Color(0xFF450A0A)
val DarkErrorContainer = Color(0xFF7F1D1D)
val DarkOnErrorContainer = Color(0xFFFEE2E2)

data class NoteToneStyle(
  val container: Color,
  val border: Color,
  val swatch: Color,
)

fun noteToneStyle(tone: NoteTone, isDark: Boolean): NoteToneStyle {
  return if (isDark) {
    when (tone) {
      NoteTone.DEFAULT -> NoteToneStyle(Color(0xFF181E29), Color(0xFF2C3548), Color(0xFF4B5563))
      NoteTone.COBALT -> NoteToneStyle(Color(0xFF17223B), Color(0xFF293F70), Color(0xFF60A5FA))
      NoteTone.AMBER -> NoteToneStyle(Color(0xFF2B2214), Color(0xFF57421D), Color(0xFFFBBF24))
      NoteTone.SAGE -> NoteToneStyle(Color(0xFF152920), Color(0xFF264D3B), Color(0xFF4ADE80))
      NoteTone.ROSE -> NoteToneStyle(Color(0xFF2D1922), Color(0xFF5A2D41), Color(0xFFFB7185))
      NoteTone.LAVENDER -> NoteToneStyle(Color(0xFF221B35), Color(0xFF43346B), Color(0xFFA78BFA))
    }
  } else {
    when (tone) {
      NoteTone.DEFAULT -> NoteToneStyle(Color(0xFFFFFFFF), Color(0xFFE3DDD1), Color(0xFFE5E7EB))
      NoteTone.COBALT -> NoteToneStyle(Color(0xFFEEF3FF), Color(0xFFCBD8FB), Color(0xFF3B82F6))
      NoteTone.AMBER -> NoteToneStyle(Color(0xFFFFF8E6), Color(0xFFF5DFAA), Color(0xFFF59E0B))
      NoteTone.SAGE -> NoteToneStyle(Color(0xFFEDF9F0), Color(0xFFC2E9CD), Color(0xFF22C55E))
      NoteTone.ROSE -> NoteToneStyle(Color(0xFFFFF0F3), Color(0xFFF6CCD7), Color(0xFFF43F5E))
      NoteTone.LAVENDER -> NoteToneStyle(Color(0xFFF4F0FF), Color(0xFFDAD0FA), Color(0xFF8B5CF6))
    }
  }
}
