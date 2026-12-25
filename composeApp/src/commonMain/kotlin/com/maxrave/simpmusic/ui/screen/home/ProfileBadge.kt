// Modified for HiteshMusic by hiteshkuber.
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

package com.maxrave.simpmusic.ui.screen.home

import com.maxrave.simpmusic.ui.component.glassDepth
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp

internal data class PersonalProfile(
    val name: String = "",
    val pet: String = profilePets.first().name,
    val photo: ImageBitmap? = null,
) {
    val displayName get() = name.ifBlank { "Local profile" }
}

@Composable
internal expect fun rememberPersonalProfile(): PersonalProfile?

@Composable
internal expect fun EditPersonalProfile(profile: PersonalProfile, onDismiss: () -> Unit)

@Composable
internal fun ProfileBadge(
    profile: PersonalProfile,
    diameter: Dp,
    description: String?,
    modifier: Modifier = Modifier,
) {
    val circle = Modifier.size(diameter).glassDepth(CircleShape, clipWhenDisabled = true).then(modifier)
    if (profile.photo != null) {
        Image(profile.photo, description, circle, contentScale = ContentScale.Crop)
        return
    }
    val pet = profilePets.firstOrNull { it.name == profile.pet } ?: profilePets.first()
    Canvas(
        circle.background(pet.backdrop).semantics {
            if (description != null) contentDescription = description
        },
    ) {
        scale(size.width / 100f, size.height / 100f, pivot = Offset.Zero) {
            pet.drawing.forEach { (color, path) -> drawPath(path, color) }
        }
    }
}
