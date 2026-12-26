/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file). In short:
 * - Do not use this code in closed-source or non-GPL software. Any software
 *   that includes it and is distributed must be released, with its full
 *   source code, under the GPL v3.
 * - Keep this notice intact and show "Based on SimpMusic by maxrave-dev"
 *   in the app's About or Credits screen.
 * - Give modified versions a different name, application ID and icon, and do
 *   not use the SimpMusic name or logo.
 * - Do not use this code to train, fine-tune or evaluate AI models.
 *
 * Violations will be reported, including DMCA takedown notices to the
 * hosting service or app store.
 */

package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.theme.LocalLiquidGlassEnabled

// Popups have a separate window. Never record that window into the layer it reads.
@Composable
internal fun glassPanelColor(base: Color = AlertDialogDefaults.containerColor): Color =
    if (LocalLiquidGlassEnabled.current) base.copy(alpha = 0.91f + LiquidGlassLook.tint * 0.07f) else base

@Composable
internal fun glassMenuColor(): Color = glassPanelColor(MenuDefaults.containerColor)

@Composable
internal fun glassMenuShape(): Shape =
    if (LocalLiquidGlassEnabled.current) RoundedCornerShape(22.dp) else MenuDefaults.shape

@Composable
internal fun Modifier.glassPanel(shape: Shape = AlertDialogDefaults.shape): Modifier {
    if (!LocalLiquidGlassEnabled.current) return this
    val colors = MaterialTheme.colorScheme
    val light = Brush.linearGradient(
        listOf(
            colors.primary.copy(alpha = 0.17f),
            colors.surface.copy(alpha = 0f),
            colors.tertiary.copy(alpha = 0.11f),
        ),
    )
    return glassDepth(shape).background(light, shape)
}

@Composable
internal fun glassDialogFrame(): Modifier = Modifier.glassPanel()

@Composable
internal fun glassMenuFrame(): Modifier = Modifier.glassPanel(glassMenuShape())

@Composable
internal fun glassMenuOption(): Modifier =
    if (LocalLiquidGlassEnabled.current) {
        Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            .glassDepth(RoundedCornerShape(15.dp), raised = false)
    } else {
        Modifier
    }

@Composable
internal fun Modifier.glassCaption(): Modifier {
    if (!LocalLiquidGlassEnabled.current) return this
    val shape = RoundedCornerShape(11.dp)
    return shadow(4.dp, shape, clip = false)
        .glassDepth(shape, raised = false)
        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.38f))
        .padding(horizontal = 8.dp, vertical = 3.dp)
}

@Composable
internal fun Modifier.glassPortrait(): Modifier {
    if (!LocalLiquidGlassEnabled.current) return clip(CircleShape)
    // Keep the original slot and click target. The outer ring and inner lens
    // leave a visible band around opaque photos as well as vector portraits.
    return glassDepth(CircleShape)
        .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.56f), CircleShape)
        .padding(3.dp)
        .glassCover(CircleShape)
}

@Composable
internal fun glassDialogAction(): Modifier = Modifier.glassDepth(CircleShape, raised = false)

@Composable
internal fun Modifier.glassSharePanel(): Modifier =
    glassPanel(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
