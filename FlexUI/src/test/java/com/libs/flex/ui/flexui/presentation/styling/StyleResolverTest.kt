package com.libs.flex.ui.flexui.presentation.styling

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.libs.flex.ui.core.domain.value.Dimension
import com.libs.flex.ui.core.domain.value.HexColor
import com.libs.flex.ui.core.domain.value.PaddingValues
import com.libs.flex.ui.core.domain.value.StyleProperties
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class StyleResolverTest {

    // === MÉTODOS PROVEEDORES (Test Data Providers) ===

    private fun givenDp(value: Float = 8f): Dimension.Dp =
        Dimension.Dp.of(value).fold(
            { error("Invalid Dimension.Dp in test fixture: $value") },
            { it }
        )

    private fun givenHexColor(raw: String = "#FF5722"): HexColor =
        HexColor.of(raw).fold(
            { error("Invalid HexColor in test fixture: $raw") },
            { it }
        )

    private fun givenPaddingValues(
        start: Float? = 4f,
        top: Float? = 8f,
        end: Float? = 12f,
        bottom: Float? = 16f
    ): PaddingValues = PaddingValues(
        start = start?.let(::givenDp),
        top = top?.let(::givenDp),
        end = end?.let(::givenDp),
        bottom = bottom?.let(::givenDp)
    )

    private fun givenStyleProperties(
        margin: PaddingValues? = null,
        elevation: Dimension.Dp? = null,
        borderRadius: Dimension.Dp? = null,
        backgroundColor: HexColor? = null,
        padding: PaddingValues? = null
    ): StyleProperties = StyleProperties(
        margin = margin,
        elevation = elevation,
        borderRadius = borderRadius,
        backgroundColor = backgroundColor,
        padding = padding
    )

    private fun Modifier.toElements(): List<Modifier.Element> =
        foldIn(mutableListOf()) { acc, element ->
            acc.apply { add(element) }
        }

    // === TESTS UNITARIOS ===

    @Test
    fun `applyFlexStyle returns receiver unchanged when properties is null`() {
        // Arrange
        val baseModifier = Modifier.padding(10.dp)

        // Act
        val result = baseModifier.applyFlexStyle(properties = null)

        // Assert
        assertSame(baseModifier, result)
    }

    @Test
    fun `applyFlexStyle returns empty Modifier when all StyleProperties fields are null`() {
        // Arrange
        val emptyProperties = givenStyleProperties()

        // Act
        val result = Modifier.applyFlexStyle(properties = emptyProperties)

        // Assert
        assertTrue(result.toElements().isEmpty())
    }

    @Test
    fun `applyFlexStyle applies modifiers in strict order margin then elevation then clip then background then padding`() {
        // Arrange
        val margin = givenPaddingValues(start = 4f, top = 4f, end = 4f, bottom = 4f)
        val elevation = givenDp(6f)
        val borderRadius = givenDp(12f)
        val backgroundColor = givenHexColor("#6200EE")
        val padding = givenPaddingValues(start = 16f, top = 16f, end = 16f, bottom = 16f)

        val properties = givenStyleProperties(
            margin = margin,
            elevation = elevation,
            borderRadius = borderRadius,
            backgroundColor = backgroundColor,
            padding = padding
        )

        val expectedShape = RoundedCornerShape(12.dp)
        val expectedMarginElement = Modifier.padding(4.dp, 4.dp, 4.dp, 4.dp).toElements().single()
        val expectedShadowElement = Modifier.shadow(6.dp, expectedShape).toElements().single()
        val expectedClipElement = Modifier.clip(expectedShape).toElements().single()
        val expectedBackgroundElement = Modifier.background(Color(0xFF6200EE)).toElements().single()
        val expectedPaddingElement = Modifier.padding(16.dp, 16.dp, 16.dp, 16.dp).toElements().single()

        // Act
        val resolvedElements = Modifier.applyFlexStyle(properties).toElements()

        // Assert
        assertEquals(5, resolvedElements.size)
        assertEquals(expectedMarginElement, resolvedElements[0])
        assertEquals(expectedShadowElement, resolvedElements[1])
        assertEquals(expectedClipElement, resolvedElements[2])
        assertEquals(expectedBackgroundElement, resolvedElements[3])
        assertEquals(expectedPaddingElement, resolvedElements[4])
        assertNotEquals(resolvedElements[0], resolvedElements[4])
    }

    @Test
    fun `applyFlexStyle skips clip and shadow modifiers when borderRadius and elevation are zero`() {
        // Arrange
        val properties = givenStyleProperties(
            elevation = givenDp(0f),
            borderRadius = givenDp(0f),
            backgroundColor = givenHexColor("#FFFFFF")
        )

        // Act
        val resolvedElements = Modifier.applyFlexStyle(properties).toElements()

        // Assert
        assertEquals(1, resolvedElements.size)
        val expectedBgElement = Modifier.background(Color(0xFFFFFFFF)).toElements().single()
        assertEquals(expectedBgElement, resolvedElements.single())
    }

    @Test
    fun `applyFlexStyle preserves receiver modifier at the start of the modifier chain`() {
        // Arrange
        val baseModifier = Modifier.padding(2.dp)
        val properties = givenStyleProperties(
            backgroundColor = givenHexColor("#000000"),
            padding = givenPaddingValues(start = 10f, top = 10f, end = 10f, bottom = 10f)
        )

        // Act
        val resolvedElements = baseModifier.applyFlexStyle(properties).toElements()

        // Assert
        assertEquals(3, resolvedElements.size)
        assertEquals(baseModifier.toElements().single(), resolvedElements[0])
        assertEquals(Modifier.background(Color(0xFF000000)).toElements().single(), resolvedElements[1])
        assertEquals(Modifier.padding(10.dp, 10.dp, 10.dp, 10.dp).toElements().single(), resolvedElements[2])
    }

    @Test
    fun `applyPadding defaults omitted edges to 0 dp and preserves receiver when null`() {
        // Arrange
        val baseModifier = Modifier.padding(2.dp)
        val partialPadding = givenPaddingValues(
            start = 8f,
            top = null,
            end = null,
            bottom = 12f
        )

        // Act
        val unchangedModifier = baseModifier.applyPadding(null)
        val paddingModifier = Modifier.applyPadding(partialPadding)

        // Assert
        assertSame(baseModifier, unchangedModifier)
        val expected = Modifier.padding(start = 8.dp, top = 0.dp, end = 0.dp, bottom = 12.dp)
        assertEquals(expected.toElements(), paddingModifier.toElements())
    }
}
