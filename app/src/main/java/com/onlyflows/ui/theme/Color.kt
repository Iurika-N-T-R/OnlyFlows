package com.onlyflows.ui.theme

import androidx.compose.ui.graphics.Color

// ── Brand palette ────────────────────────────────────────────────────────────

val FlowBlue        = Color(0xFF4A90D9)
val FlowBlueDark    = Color(0xFF3A7BC8)
val FlowBlueLight   = Color(0xFFEBF4FF)

val FlowGold        = Color(0xFFF5C542)   // ⭐ Today star
val FlowMoon        = Color(0xFF6B7EAE)   // 🌙 This Evening
val FlowRed         = Color(0xFFE04444)   // 🚩 Flag / priority
val FlowGreen       = Color(0xFF10B981)
val FlowPurple      = Color(0xFF8B5CF6)
val FlowOrange      = Color(0xFFF59E0B)
val FlowPink        = Color(0xFFEC4899)

// ── Light theme surfaces ──────────────────────────────────────────────────────

val SurfaceLight            = Color(0xFFFFFFFF)
val SurfaceContainerLight   = Color(0xFFF5F5F5)
val SurfaceCardLight        = Color(0xFFFFFFFF)
val AgendaCardBgLight       = Color(0xFFF0F4F8)

// Neutral rungs of the M3 surfaceContainer ladder. Left unset, these fall back to the
// baseline M3 palette, which is purple-tinted and clashes with this neutral scheme.
val SurfaceContainerLowLight     = Color(0xFFFAFAFA)
val SurfaceContainerHighLight    = Color(0xFFEFEFEF)
val SurfaceContainerHighestLight = Color(0xFFE8E8E8)
val SurfaceDimLight              = Color(0xFFE0E0E0)

val OnSurfaceLight          = Color(0xFF1A1A1A)
val OnSurfaceVariantLight   = Color(0xFF6B7280)
val OutlineLight            = Color(0xFF9CA3AF) // M3 "outline": borders and off-state switches must stay visible
val OutlineVariantLight     = Color(0xFFF3F4F6)

// ── Dark theme surfaces ───────────────────────────────────────────────────────

val SurfaceDark             = Color(0xFF161B22)
val SurfaceContainerDark    = Color(0xFF1C2330)
val SurfaceCardDark         = Color(0xFF1E2530)

val SurfaceContainerLowestDark  = Color(0xFF10151C)
val SurfaceContainerHighDark    = Color(0xFF232B3A)
val SurfaceContainerHighestDark = Color(0xFF2A3344)
val AgendaCardBgDark        = Color(0xFF1A2235)
val ModalDark               = Color(0xFF1E2635)

val OnSurfaceDark           = Color(0xFFF0F4F8)
val OnSurfaceVariantDark    = Color(0xFF8B9BB4)
val OutlineDark             = Color(0xFF5B6678)
val OutlineVariantDark      = Color(0xFF232D3F)

// ── Date badge ────────────────────────────────────────────────────────────────

val DateBadgeOverdueBg      = Color(0xFFFFEBEB)
val DateBadgeOverdueFg      = Color(0xFFE04444)
val DateBadgeTodayBg        = Color(0xFFFFF4E6)
val DateBadgeTodayFg        = Color(0xFFF59E0B)
val DateBadgeFutureBg       = Color(0xFFF0F4F8)
val DateBadgeFutureFg       = Color(0xFF6B7280)
val DateBadgeDarkBg         = Color(0xFF2A3448)
val DateBadgeDarkFg         = Color(0xFF8B9BB4)
// Dark mode per-state variants
val DateBadgeOverdueDarkBg  = Color(0xFF3D1515)
val DateBadgeOverdueDarkFg  = Color(0xFFFF8080)
val DateBadgeTodayDarkBg    = Color(0xFF3D2E10)
val DateBadgeTodayDarkFg    = Color(0xFFF59E0B)
val DateBadgeFutureDarkBg   = Color(0xFF2A3448)
val DateBadgeFutureDarkFg   = Color(0xFF8B9BB4)

// ── Tag chip ─────────────────────────────────────────────────────────────────

val TagChipBgLight          = Color(0xFFECFDF5)
val TagChipFgLight          = Color(0xFF059669)
val TagChipBgDark           = Color(0xFF1A3028)
val TagChipFgDark           = Color(0xFF34D399)

// ── FAB ──────────────────────────────────────────────────────────────────────

val FabBlue                 = Color(0xFF4A90D9)
val FabBlueDark             = Color(0xFF3A7BC8)

// ── Checklist circle ─────────────────────────────────────────────────────────

val ChecklistCircleOutline  = Color(0xFF4A90D9)
val ChecklistCircleFill     = Color(0xFF4A90D9)
