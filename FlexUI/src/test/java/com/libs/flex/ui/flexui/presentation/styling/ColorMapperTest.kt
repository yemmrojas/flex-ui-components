package com.libs.flex.ui.flexui.presentation.styling

import androidx.compose.ui.graphics.Color
import com.libs.flex.ui.core.domain.value.HexColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorMapperTest {

    // === MÉTODOS PROVEEDORES (Test Data Providers) ===

    private fun givenHexColor(raw: String = "#FF5722"): HexColor =
        HexColor.of(raw).fold(
            { error("Invalid HexColor in test fixture: $raw") },
            { it }
        )

    // === TESTS UNITARIOS ===

    @Test
    fun `map converts 6-digit RGB hex color with full opacity via Rgb6ColorStrategy`() {
        // Arrange
        val hexRed = givenHexColor("#FF0000")
        val hexGreen = givenHexColor("#00FF00")
        val hexBlue = givenHexColor("#0000FF")

        // Act & Assert
        assertEquals(Color(0xFFFF0000), ColorMapper.map(hexRed))
        assertEquals(Color(0xFF00FF00), ColorMapper.map(hexGreen))
        assertEquals(Color(0xFF0000FF), ColorMapper.map(hexBlue))
    }

    @Test
    fun `map expands 3-digit shorthand RGB hex color accurately via Rgb3ColorStrategy`() {
        // Arrange
        val shortRed = givenHexColor("#F00")
        val shortWhite = givenHexColor("#FFF")
        val shortCustom = givenHexColor("#ABC")

        // Act & Assert
        assertEquals(Color(0xFFFF0000), ColorMapper.map(shortRed))
        assertEquals(Color(0xFFFFFFFF), ColorMapper.map(shortWhite))
        assertEquals(Color(0xFFAABBCC), ColorMapper.map(shortCustom))
    }

    @Test
    fun `map preserves alpha channel in 8-digit ARGB hex color via Argb8ColorStrategy`() {
        // Arrange
        val halfAlphaRed = givenHexColor("#80FF0000")
        val transparentBlack = givenHexColor("#00000000")
        val opaqueCustom = givenHexColor("#FF1A2B3C")

        // Act & Assert
        assertEquals(Color(0x80FF0000), ColorMapper.map(halfAlphaRed))
        assertEquals(Color(0x00000000), ColorMapper.map(transparentBlack))
        assertEquals(Color(0xFF1A2B3C), ColorMapper.map(opaqueCustom))
    }

    @Test
    fun `map handles lowercase and mixed-case hexadecimal characters`() {
        // Arrange
        val lowerCase = givenHexColor("#ff5722")
        val upperCase = givenHexColor("#FF5722")
        val mixedShort = givenHexColor("#f0A")

        // Act & Assert
        assertEquals(ColorMapper.map(upperCase), ColorMapper.map(lowerCase))
        assertEquals(Color(0xFFFF00AA), ColorMapper.map(mixedShort))
    }

    @Test
    fun `individual strategies report support only for their respective digit counts`() {
        // Assert RGB3
        assertTrue(Rgb3ColorStrategy.supports(3))
        assertFalse(Rgb3ColorStrategy.supports(6))

        // Assert RGB6
        assertTrue(Rgb6ColorStrategy.supports(6))
        assertFalse(Rgb6ColorStrategy.supports(8))

        // Assert ARGB8
        assertTrue(Argb8ColorStrategy.supports(8))
        assertFalse(Argb8ColorStrategy.supports(3))
    }
}
