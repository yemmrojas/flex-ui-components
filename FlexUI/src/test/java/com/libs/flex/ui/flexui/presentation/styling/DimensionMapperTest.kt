package com.libs.flex.ui.flexui.presentation.styling

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.libs.flex.ui.core.domain.value.Dimension
import com.libs.flex.ui.core.domain.value.FontSize
import org.junit.Assert.assertEquals
import org.junit.Test

class DimensionMapperTest {

    // === MÉTODOS PROVEEDORES (Test Data Providers) ===

    private fun givenDp(value: Float = 16f): Dimension.Dp =
        Dimension.Dp.of(value).fold(
            { error("Invalid Dimension.Dp in test fixture: $value") },
            { it }
        )

    private fun givenFontSize(value: Float = 14f): FontSize =
        FontSize.of(value).fold(
            { error("Invalid FontSize in test fixture: $value") },
            { it }
        )

    // === TESTS UNITARIOS ===

    @Test
    fun `toComposeDp converts zero and positive domain Dp values to Compose Dp`() {
        // Arrange
        val zeroDp = givenDp(0f)
        val standardDp = givenDp(24.5f)

        // Act & Assert
        assertEquals(0.dp, zeroDp.toComposeDp())
        assertEquals(24.5.dp, standardDp.toComposeDp())
    }

    @Test
    fun `toComposeSp converts domain FontSize to scalable Compose TextUnit in sp`() {
        // Arrange
        val bodyFontSize = givenFontSize(14f)
        val headlineFontSize = givenFontSize(22.5f)

        // Act & Assert
        assertEquals(14.sp, bodyFontSize.toComposeSp())
        assertEquals(22.5.sp, headlineFontSize.toComposeSp())
    }
}
