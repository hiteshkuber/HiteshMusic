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

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.theme.LocalForceDarkText
import com.maxrave.simpmusic.ui.theme.LocalIsDarkTheme
import com.maxrave.simpmusic.ui.theme.LocalLiquidGlassEnabled

// Inside the recorded page, sampling its backdrop would feed the layer back into
// itself. Use a translucent base and cached lighting here. Only floating surfaces
// outside that layer use the refractive shader in LiquidGlassContainer.
@Composable
internal fun Modifier.glassDepth(
    shape: Shape,
    raised: Boolean = true,
    artwork: Boolean = false,
    clipWhenDisabled: Boolean = false,
    dark: Boolean = LocalIsDarkTheme.current || LocalForceDarkText.current,
): Modifier {
    if (!LocalLiquidGlassEnabled.current) return if (clipWhenDisabled) clip(shape) else this
    val accent = MaterialTheme.colorScheme.primary
    val strength = if (raised) 1f else 0.76f
    val rim =
        remember(dark, strength, accent) {
            Brush.linearGradient(
                0f to Color.White.copy(alpha = 0.86f * strength),
                0.32f to Color.White.copy(alpha = 0.22f * strength),
                0.68f to Color.Black.copy(alpha = (if (dark) 0.24f else 0.14f) * strength),
                1f to accent.copy(alpha = 0.64f * strength),
            )
        }
    val base = if (raised) shadow(10.dp, shape, clip = false) else this
    return base
        .border(if (raised) 1.4.dp else 1.dp, rim, shape)
        .clip(shape)
        .drawWithCache {
            // Keep the center clear for labels and cover art. The lower edge
            // picks up a small reflection of the user's theme color.
            val tint = 0.095f + 0.12f * LiquidGlassLook.frosting - 0.065f * LiquidGlassLook.clearing
            val wash = accent.copy(alpha = tint * strength)
            val body = (if (dark) Color.White else Color.Black).copy(alpha = strength * if (dark) 0.055f else 0.035f)
            // Light catches a thin bevel independently of the height of the card.
            val lip = (3.dp.toPx() / size.height.coerceAtLeast(1f)).coerceIn(0.003f, 0.10f)
            val shine = if (artwork) 0.52f else strength
            val glint =
                Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.18f * shine), Color.White.copy(alpha = 0f)),
                    center = Offset(size.width * 0.17f, -size.height * 0.18f),
                    radius = (size.minDimension * 0.92f).coerceAtLeast(1f),
                )
            val reflection =
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = (if (dark) 0.44f else 0.60f) * shine),
                    lip to Color.White.copy(alpha = 0.14f * shine),
                    0.33f to Color.White.copy(alpha = 0f),
                    0.79f to Color.Black.copy(alpha = 0f),
                    1f - lip to Color.Black.copy(alpha = 0.18f * shine),
                    1f to accent.copy(alpha = 0.35f * shine),
                )
            onDrawWithContent {
                if (!artwork) {
                    drawRect(body)
                    drawRect(wash)
                }
                drawContent()
                drawRect(glint)
                drawRect(reflection)
            }
        }
}

// No per-row elevation layers or gesture handlers in lazy lists.
@Composable
internal fun Modifier.glassRow(forceDark: Boolean): Modifier =
    if (LocalLiquidGlassEnabled.current) {
        padding(horizontal = 3.dp, vertical = 2.dp)
            .glassDepth(RoundedCornerShape(16.dp), raised = false, dark = forceDark || LocalIsDarkTheme.current)
    } else {
        this
    }

// Covers have their own clear lens. Preserve the original pixels through the center.
@Composable
internal fun Modifier.glassCover(shape: Shape): Modifier =
    glassDepth(shape, raised = false, artwork = true, clipWhenDisabled = true)

// A shared light source for the navigation content, outside individual scrolling items.
// Draw after opaque page fills so the corners remain visible across destinations.
@Composable
internal fun Modifier.glassLighting(enabled: Boolean): Modifier {
    if (!enabled || !LocalLiquidGlassEnabled.current) return this
    val colors = MaterialTheme.colorScheme
    val opacity = if (LocalIsDarkTheme.current) 0.095f else 0.065f
    return drawWithCache {
        val radius = (size.minDimension * 0.92f).coerceAtLeast(1f)
        fun light(color: Color, center: Offset) =
            Brush.radialGradient(
                listOf(color.copy(alpha = opacity), color.copy(alpha = 0f)),
                center = center,
                radius = radius,
            )
        val top = light(colors.primary, Offset.Zero)
        val bottom = light(colors.tertiary, Offset(size.width, size.height))
        onDrawWithContent {
            drawContent()
            drawRect(top)
            drawRect(bottom)
        }
    }
}
