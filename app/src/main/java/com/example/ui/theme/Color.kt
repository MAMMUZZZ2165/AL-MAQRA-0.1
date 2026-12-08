package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// AL MAQRA Luxury Dark Emerald & Gold Silk + Dark Glassmorphism + Cream Beige Palette
// Core 3-Color Foundation: Dark Emerald (#02110C) + Olive Green (#1A422F) + Cream Beige (#F3EBD6)
val DarkEmerald = Color(0xFF02110C)
val OliveGreen = Color(0xFF1A422F)
val CreamBeige = Color(0xFFF3EBD6)
val ChampagneGold = Color(0xFFD9C293)

// Atmospheric Silk & Deep Emerald Depth Tokens
val EmeraldDepthMid = Color(0xFF0A2419)
val OliveLuminance = Color(0xFF285C42)
val OliveSoftMist = Color(0xFF476F5A)
val CreamGlowSoft = Color(0xFFFAF6EC)
val CreamBeigeDeep = Color(0xFFE5DAC0)
// Translucent inner dark-glass surface for inputs, nested pills & chips inside dark glass cards
val CreamSandFill = Color(0xFF071B13).copy(alpha = 0.62f)

// Dark Tinted Glassmorphism Surface & Crisp 1px Cream Beige Border Tokens
// Matches rgba(2, 17, 12, 0.55) dark glass with rgba(243, 235, 214, 0.35) cream borders
val SmokedGlassTop = Color(0xFF082017).copy(alpha = 0.62f)
val SmokedGlassBottom = Color(0xFF02110C).copy(alpha = 0.55f)
val SmokedGlassElevatedTop = Color(0xFF0E2B20).copy(alpha = 0.72f)
val SmokedGlassElevatedBottom = Color(0xFF041710).copy(alpha = 0.64f)
val SmokedGlassPillFill = Color(0xFF02110C).copy(alpha = 0.48f)
val SmokedGlassBorderTop = Color(0xFFF3EBD6).copy(alpha = 0.85f)
val SmokedGlassBorderBottom = Color(0xFFF3EBD6).copy(alpha = 0.58f)
val SmokedSheetSurface = Color(0xFF071A13)
val SmokedSheetSurfaceElevated = Color(0xFF102A20)

// Glassmorphism Surface & Border Aliases (unified across all cards & components)
val GlassCardTop = SmokedGlassTop
val GlassCardBottom = SmokedGlassBottom
val GlassCardSubtleTop = SmokedGlassTop
val GlassCardSubtleBottom = SmokedGlassBottom
val GlassPillSurface = SmokedGlassPillFill
val GlassPillHighSurface = Color(0xFF0B2219).copy(alpha = 0.76f)
val GlassBorderSpecular = Color(0xFFF3EBD6).copy(alpha = 0.90f)
val GlassBorderCream = Color(0xFFF3EBD6).copy(alpha = 0.72f)
val GlassBorderDark = SmokedGlassBorderBottom

// High-Contrast Ink Tokens for Dark Glassmorphism
val OnDarkCream = Color(0xFFFFFFFF)
val OnDarkCreamMuted = CreamBeige.copy(alpha = 0.80f)
// Crisp Off-White & Soft Cream Beige ink across all dark glassmorphic cards, dialogs & sheets
val OnGlassInk = Color(0xFFFFFFFF)
val OnGlassInkMuted = CreamBeige.copy(alpha = 0.76f)

// Harmonized Theme Aliases (Dark Emerald Silk Glassmorphism)
val WarmCream = CreamBeige
val SplashCream = CreamBeige
val DeepForestGreen = OliveGreen
val DeepForestDark = DarkEmerald
val ForestContainer = SmokedSheetSurfaceElevated
val SoftEmerald = Color(0xFF66C296)
val EmeraldLive = Color(0xFF4ADE80)
val EmeraldSoftTint = CreamBeige.copy(alpha = 0.14f)
val CinematicWarmLight = CreamGlowSoft
val CinematicCreamDeep = CreamBeigeDeep
val CinematicForestVeil = OliveGreen
val CinematicGoldMist = ChampagneGold

val WarmParchment = SmokedSheetSurface
val SecondaryParchment = SmokedSheetSurfaceElevated
val ParchmentBorder = GlassBorderCream
val PureWhite = Color(0xFFFFFFFF)

val TextForestPrimary = Color(0xFFFFFFFF)
val TextForestMuted = CreamBeige.copy(alpha = 0.76f)

val HeritageGold = ChampagneGold
val HeritageGoldSoft = ChampagneGold.copy(alpha = 0.18f)
val HeritageGoldDark = CreamBeige

val StatusWarningBg = ChampagneGold.copy(alpha = 0.18f)
val StatusWarningText = Color(0xFFF6D99F)
val StatusErrorBg = Color(0xFFEF4444).copy(alpha = 0.18f)
val StatusErrorText = Color(0xFFFFA5A5)
val StatusInfoBg = CreamBeige.copy(alpha = 0.14f)
val StatusInfoText = CreamBeige

// Exception 1: Green / Yellow / Red Quran Recitation Instant Correction Highlights
val RecitationCorrectGreen = Color(0xFF4ADE80)
val RecitationCorrectBg = Color(0xFF22C55E).copy(alpha = 0.18f)
val RecitationIntermediateYellow = Color(0xFFFBBF24)
val RecitationIntermediateBg = Color(0xFFF59E0B).copy(alpha = 0.18f)
val RecitationWrongRed = Color(0xFFF87171)
val RecitationWrongBg = Color(0xFFEF4444).copy(alpha = 0.18f)

// Exception 2: Colorful Kids' Qaida Cards Palette
val QaidaCardCoral = Color(0xFFFFE0DB)
val QaidaCardCoralAccent = Color(0xFFD84315)
val QaidaCardSky = Color(0xFFD9F0FF)
val QaidaCardSkyAccent = Color(0xFF0277BD)
val QaidaCardSunny = Color(0xFFFFF3C4)
val QaidaCardSunnyAccent = Color(0xFFE65100)
val QaidaCardMint = Color(0xFFD6F6E5)
val QaidaCardMintAccent = Color(0xFF1B8A5A)
val QaidaCardLavender = Color(0xFFECE2FF)
val QaidaCardLavenderAccent = Color(0xFF6A1B9A)
val QaidaCardBerry = Color(0xFFFFDFEE)
val QaidaCardBerryAccent = Color(0xFFAD1457)
