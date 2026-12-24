package com.fuwanime.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** The colours around the Home shelf: the light that falls on it, the board it stands on and the cases themselves. */
@Immutable
data class ShelfColors(
    /** Top of the app's top bar, fading into the page. */
    val header: Color,
    /** The stage where it starts and below the board. */
    val stage: Color,
    /** The stage right behind the board; the wall behind the cases runs from [stage] to here. */
    val glow: Color,
    val onStage: Color,
    val onStageVariant: Color,
    /** The line on what is new about a title. */
    val note: Color,
    /** The board the cases stand on, as layers from top to bottom. */
    val lip: List<Color>,
    val spineTop: Color,
    val spineBottom: Color,
    /** How much of the poster's own colour a spine takes on (0..1). */
    val spineTint: Float,
    val button: Color,
    val buttonEnd: Color,
    val onButton: Color,
    /** Where a progress line starts; it ends in the tertiary role. */
    val progressStart: Color,
    /** The page as it sinks under the bottom bar. */
    val pageEnd: Color,
)

/** Purple fading to white in five layers, like the sleeve edges of the murasaki no usuyo robe set. */
private val Usuyo = listOf(Color(0xFFFDF4FF), Color(0xFFE5C6E8), Color(0xFFC797CC), Color(0xFFA468A8), Color(0xFF8A4A86))

/** Anime: dark at the top, light on the board. */
private val AnimeShelf = ShelfColors(
    header = Color(0xFF522759),
    stage = Color(0xFF763568),
    glow = Color(0xFF96508F),
    onStage = Color(0xFFFDF4FF),
    onStageVariant = Color(0xFFE6CFEA),
    note = Color(0xFFF1DCF4),
    lip = Usuyo,
    spineTop = Color(0xFF784773),
    spineBottom = Color(0xFF462048),
    spineTint = 0.05f,
    button = Color(0xFFFDF4FF),
    buttonEnd = Color(0xFFE5C6E8),
    onButton = Color(0xFF2D1238),
    progressStart = Color(0xFFC797CC),
    pageEnd = Color(0xFF5C2B5E),
)

/** Manga turns the light around: bright at the top, deep on the board. */
private val MangaShelf = AnimeShelf.copy(
    header = Color(0xFF8A4A86),
    glow = Color(0xFF4A2350),
    spineTop = Color(0xFF5E2C60),
    spineBottom = Color(0xFF895087),
)

/** Shelf colours worked out from any scheme, for light and wallpaper colours: one family, flat, sunk towards the page. */
internal fun ColorScheme.shelfColors(): ShelfColors {
    val stage = lerp(primaryContainer, background, 0.42f)
    val spine = lerp(primaryContainer, primary, 0.12f)
    return ShelfColors(
        header = surface,
        stage = stage,
        glow = stage,
        onStage = onBackground,
        onStageVariant = onSurfaceVariant,
        note = primary,
        lip = listOf(lerp(stage, onBackground, 0.18f)),
        spineTop = spine,
        spineBottom = spine,
        spineTint = 0.16f,
        button = primary,
        buttonEnd = primary,
        onButton = onPrimary,
        progressStart = tertiary,
        pageEnd = background,
    )
}

/** [fixed] is the app's own dark palette, as opposed to light or wallpaper colours. */
internal fun shelfColors(scheme: ColorScheme, reading: Boolean, fixed: Boolean): ShelfColors {
    if (!fixed) return scheme.shelfColors()
    val shelf = if (reading) MangaShelf else AnimeShelf
    // AMOLED keeps its pure black page; the shelf stays a purple block on it.
    return if (scheme.background == Color.Black) shelf.copy(header = Color.Black, pageEnd = Color.Black) else shelf
}

internal fun lerp(a: ShelfColors, b: ShelfColors, t: Float) = ShelfColors(
    header = lerp(a.header, b.header, t),
    stage = lerp(a.stage, b.stage, t),
    glow = lerp(a.glow, b.glow, t),
    onStage = lerp(a.onStage, b.onStage, t),
    onStageVariant = lerp(a.onStageVariant, b.onStageVariant, t),
    note = lerp(a.note, b.note, t),
    lip = a.lip.zip(b.lip) { from, to -> lerp(from, to, t) },
    spineTop = lerp(a.spineTop, b.spineTop, t),
    spineBottom = lerp(a.spineBottom, b.spineBottom, t),
    spineTint = a.spineTint + (b.spineTint - a.spineTint) * t,
    button = lerp(a.button, b.button, t),
    buttonEnd = lerp(a.buttonEnd, b.buttonEnd, t),
    onButton = lerp(a.onButton, b.onButton, t),
    progressStart = lerp(a.progressStart, b.progressStart, t),
    pageEnd = lerp(a.pageEnd, b.pageEnd, t),
)

/** Null outside the app's navigation; the shelf then takes its colours from the current scheme. */
val LocalShelfColors = compositionLocalOf<ShelfColors?> { null }
