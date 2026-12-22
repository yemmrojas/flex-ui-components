package com.libs.flex.ui.flexui.presentation.styling

import androidx.compose.ui.graphics.Color
import com.libs.flex.ui.core.domain.value.HexColor

private const val HEX_RADIX = 16
private const val FULL_OPACITY = 0xFF

/**
 * Strategy contract for converting a specific hexadecimal format into a Jetpack Compose [Color].
 */
internal sealed interface HexColorStrategy {
    fun supports(hexDigitsCount: Int): Boolean
    fun parse(rawHex: String): Color
}

/**
 * Strategy for 3-digit shorthand hex colors (`#RGB` -> `#FFRRGGBB`).
 * Uses bitwise nibble expansion (`(n shl 4) or n`) with zero heap allocations.
 */
internal data object Rgb3ColorStrategy : HexColorStrategy {
    private const val EXPECTED_DIGITS = 3

    override fun supports(hexDigitsCount: Int): Boolean = hexDigitsCount == EXPECTED_DIGITS

    override fun parse(rawHex: String): Color = Color(
        red = expandNibble(rawHex, index = 1),
        green = expandNibble(rawHex, index = 2),
        blue = expandNibble(rawHex, index = 3),
        alpha = FULL_OPACITY
    )
}

/**
 * Strategy for 6-digit standard hex colors (`#RRGGBB` -> `#FFRRGGBB`).
 */
internal data object Rgb6ColorStrategy : HexColorStrategy {
    private const val EXPECTED_DIGITS = 6

    override fun supports(hexDigitsCount: Int): Boolean = hexDigitsCount == EXPECTED_DIGITS

    override fun parse(rawHex: String): Color = Color(
        red = parseByte(rawHex, startIndex = 1),
        green = parseByte(rawHex, startIndex = 3),
        blue = parseByte(rawHex, startIndex = 5),
        alpha = FULL_OPACITY
    )
}

/**
 * Strategy for 8-digit hex colors with explicit alpha channel (`#AARRGGBB`).
 */
internal data object Argb8ColorStrategy : HexColorStrategy {
    private const val EXPECTED_DIGITS = 8

    override fun supports(hexDigitsCount: Int): Boolean = hexDigitsCount == EXPECTED_DIGITS

    override fun parse(rawHex: String): Color = Color(
        alpha = parseByte(rawHex, startIndex = 1),
        red = parseByte(rawHex, startIndex = 3),
        green = parseByte(rawHex, startIndex = 5),
        blue = parseByte(rawHex, startIndex = 7)
    )
}

private fun expandNibble(rawHex: String, index: Int): Int {
    val nibble = rawHex[index].digitToInt(HEX_RADIX)
    return (nibble shl 4) or nibble
}

private fun parseByte(rawHex: String, startIndex: Int): Int {
    val high = rawHex[startIndex].digitToInt(HEX_RADIX)
    val low = rawHex[startIndex + 1].digitToInt(HEX_RADIX)
    return (high shl 4) or low
}

/**
 * Maps validated domain [HexColor] value objects into Jetpack Compose [Color] instances
 * by delegating to the appropriate [HexColorStrategy] (RGB3, RGB6, ARGB8).
 */
object ColorMapper {

    private val strategies: List<HexColorStrategy> = listOf(
        Rgb3ColorStrategy,
        Rgb6ColorStrategy,
        Argb8ColorStrategy
    )

    /**
     * Converts a domain [HexColor] into a Compose [Color] without intermediate string allocations.
     */
    fun map(hexColor: HexColor): Color {
        val raw = hexColor.value
        val hexDigitsCount = raw.length - 1 // Excludes leading '#' guaranteed by HexColor invariant
        val strategy = strategies.firstOrNull { it.supports(hexDigitsCount) }
        return strategy?.parse(raw) ?: Color.Unspecified
    }
}
