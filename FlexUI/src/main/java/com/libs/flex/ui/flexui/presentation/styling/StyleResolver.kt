package com.libs.flex.ui.flexui.presentation.styling

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.libs.flex.ui.core.domain.value.Dimension
import com.libs.flex.ui.core.domain.value.HexColor
import com.libs.flex.ui.core.domain.value.PaddingValues
import com.libs.flex.ui.core.domain.value.StyleProperties

/**
 * Resolves domain [StyleProperties] onto this Jetpack Compose [Modifier] chain.
 *
 * Enforces a strict outer-to-inner modifier pipeline so that margins, shadows,
 * corner clipping, backgrounds, and internal paddings render without visual artifacts:
 * 1. External Margin (`margin`)
 * 2. Elevation Shadow (`elevation`)
 * 3. Corner Clipping (`borderRadius`)
 * 4. Background Color (`backgroundColor`)
 * 5. Internal Padding (`padding`)
 *
 * Returns this [Modifier] unchanged when [properties] is `null`.
 */
fun Modifier.applyFlexStyle(properties: StyleProperties?): Modifier {
    if (properties == null) return this

    val cornerRadiusDp = properties.borderRadius?.toComposeDp() ?: 0.dp
    val shape = RoundedCornerShape(cornerRadiusDp)

    return this
        .applyPadding(properties.margin)
        .applyElevation(properties.elevation, shape)
        .applyCornerClip(cornerRadiusDp, shape)
        .applyBackground(properties.backgroundColor)
        .applyPadding(properties.padding)
}

internal fun Modifier.applyPadding(paddingValues: PaddingValues?): Modifier {
    if (paddingValues == null) return this
    return this.padding(
        start = paddingValues.start?.toComposeDp() ?: 0.dp,
        top = paddingValues.top?.toComposeDp() ?: 0.dp,
        end = paddingValues.end?.toComposeDp() ?: 0.dp,
        bottom = paddingValues.bottom?.toComposeDp() ?: 0.dp
    )
}

private fun Modifier.applyElevation(elevation: Dimension.Dp?, shape: Shape): Modifier {
    val elevationDp = elevation?.toComposeDp() ?: return this
    return if (elevationDp > 0.dp) this.shadow(elevation = elevationDp, shape = shape) else this
}

private fun Modifier.applyCornerClip(cornerRadiusDp: Dp, shape: Shape): Modifier =
    if (cornerRadiusDp > 0.dp) this.clip(shape) else this

private fun Modifier.applyBackground(backgroundColor: HexColor?): Modifier =
    if (backgroundColor != null) this.background(ColorMapper.map(backgroundColor)) else this
