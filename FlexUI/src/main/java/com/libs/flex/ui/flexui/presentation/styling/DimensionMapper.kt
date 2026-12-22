package com.libs.flex.ui.flexui.presentation.styling

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.libs.flex.ui.core.domain.value.Dimension
import com.libs.flex.ui.core.domain.value.FontSize

/**
 * Converts this validated domain [Dimension.Dp] value object into a Jetpack Compose [Dp].
 */
fun Dimension.Dp.toComposeDp(): Dp = value.dp

/**
 * Converts this validated domain [FontSize] value object into a scalable Jetpack Compose [TextUnit] (`sp`),
 * honoring system accessibility font scaling.
 */
fun FontSize.toComposeSp(): TextUnit = value.sp
