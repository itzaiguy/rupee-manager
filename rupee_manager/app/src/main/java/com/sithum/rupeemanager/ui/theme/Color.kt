package com.sithum.rupeemanager.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Rupee's hand-tuned palette. We intentionally do not use Material You dynamic color: a finance
 * app benefits from a stable, recognisable brand palette rather than one that changes with the
 * user's wallpaper. The palette keeps the original app's restrained dark/light identity but adds
 * a proper tonal ladder (surfaceContainer*) and a third "money" accent (gold, for savings) so the
 * UI reads with more depth and hierarchy.
 */

// Semantic money colors — shared by both themes so a transaction always reads the same way.
val IncomeColor = Color(0xFF32D583)
val IncomeColorDim = Color(0xFF1B8F5B)
val ExpenseColor = Color(0xFFFF6B6B)
val ExpenseColorDim = Color(0xFFCE4949)
val SavingsGold = Color(0xFFE8B94E)
val SavingsGoldDim = Color(0xFFB6860F)

// Category accent cycle, used for the Insights donut chart and category dots. Deliberately
// distinct from the semantic colors above so a glance never confuses "category" with "income".
val CategoryPalette = listOf(
    Color(0xFF7C9CFF),
    Color(0xFFE8B94E),
    Color(0xFF32C7C7),
    Color(0xFFE8847C),
    Color(0xFFB08CF2),
    Color(0xFF6FCF97),
    Color(0xFFF2994A),
    Color(0xFF56B4E9),
    Color(0xFFD98CC3),
    Color(0xFF9AA5B1)
)

// ---- Dark theme: restrained, near-black, soft blue-white primary instead of stark white ----
val DarkPrimary = Color(0xFFE7ECF7)
val DarkOnPrimary = Color(0xFF10151F)
val DarkSecondary = Color(0xFFC6CEDC)
val DarkOnSecondary = Color(0xFF121722)
val DarkBackground = Color(0xFF07090D)
val DarkOnBackground = Color(0xFFF2F4F8)
val DarkSurface = Color(0xFF0B0E13)
val DarkOnSurface = Color(0xFFF2F4F8)
val DarkSurfaceVariant = Color(0xFF232A35)
val DarkOnSurfaceVariant = Color(0xFFAEB7C4)
val DarkOutline = Color(0xFF333B47)
val DarkOutlineVariant = Color(0xFF232A35)
val DarkSurfaceContainerLowest = Color(0xFF040508)
val DarkSurfaceContainerLow = Color(0xFF0D1015)
val DarkSurfaceContainer = Color(0xFF12161D)
val DarkSurfaceContainerHigh = Color(0xFF1B2029)
val DarkSurfaceContainerHighest = Color(0xFF252B35)

// ---- Light theme: white surfaces with a confident blue accent ----
val LightPrimary = Color(0xFF2F5FE0)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightSecondary = Color(0xFFDCE6FD)
val LightOnSecondary = Color(0xFF17366F)
val LightBackground = Color(0xFFF3F6FC)
val LightOnBackground = Color(0xFF151B2C)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF151B2C)
val LightSurfaceVariant = Color(0xFFE7EDFB)
val LightOnSurfaceVariant = Color(0xFF4C5876)
val LightOutline = Color(0xFFD2DCF0)
val LightOutlineVariant = Color(0xFFE7EDFB)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF7F9FE)
val LightSurfaceContainer = Color(0xFFF0F3FB)
val LightSurfaceContainerHigh = Color(0xFFE9EEFA)
val LightSurfaceContainerHighest = Color(0xFFE1E8F7)
