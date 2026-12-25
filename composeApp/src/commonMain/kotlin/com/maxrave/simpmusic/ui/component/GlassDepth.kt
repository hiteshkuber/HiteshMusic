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
    clipWhenDisabled: Boolean = false,
    dark: Boolean = LocalIsDarkTheme.current || LocalForceDarkText.current,
): Modifier {
    if (!LocalLiquidGlassEnabled.current) return if (clipWhenDisabled) clip(shape) else this
    val accent = MaterialTheme.colorScheme.primary
    val strength = if (raised) 1f else 0.55f
    val rim =
        remember(dark, strength, accent) {
            Brush.linearGradient(
                0f to Color.White.copy(alpha = 0.62f * strength),
                0.32f to Color.White.copy(alpha = 0.12f * strength),
                0.68f to Color.Black.copy(alpha = (if (dark) 0.24f else 0.14f) * strength),
                1f to accent.copy(alpha = 0.45f * strength),
            )
        }
    val base = if (raised) shadow(5.dp, shape, clip = false) else this
    return base
        .border(1.dp, rim, shape)
        .clip(shape)
        .drawWithCache {
            // Keep the center clear for labels and cover art. The lower edge
            // picks up a small reflection of the user's theme color.
            val tint = 0.055f + 0.09f * LiquidGlassLook.frosting - 0.045f * LiquidGlassLook.clearing
            val wash = accent.copy(alpha = tint * strength)
            val reflection =
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = (if (dark) 0.17f else 0.32f) * strength),
                    0.33f to Color.White.copy(alpha = 0f),
                    0.79f to Color.Black.copy(alpha = 0f),
                    0.96f to Color.Black.copy(alpha = 0.075f * strength),
                    1f to accent.copy(alpha = 0.14f * strength),
                )
            onDrawWithContent {
                drawRect(wash)
                drawContent()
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
