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

import androidx.compose.foundation.shape.RoundedCornerShape
import com.maxrave.simpmusic.ui.component.glassPanelColor
import com.maxrave.simpmusic.ui.component.glassDialogFrame
import com.maxrave.simpmusic.ui.component.glassDepth
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.AtomicFile
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File

private var currentProfile by mutableStateOf<PersonalProfile?>(null)
private val profileLock = Mutex()

private fun Context.profileFile() = AtomicFile(File(noBackupFilesDir, "local-profile-v1"))

private fun Context.readProfile(): PersonalProfile =
    try {
        DataInputStream(profileFile().openRead()).use { input ->
            val name = input.readUTF()
            val pet = input.readUTF()
            val photo = if (input.readBoolean()) BitmapFactory.decodeStream(input)?.asImageBitmap() else null
            PersonalProfile(name, pet, photo)
        }
    } catch (_: java.io.IOException) {
        PersonalProfile()
    }

private fun Context.writeProfile(profile: PersonalProfile) {
    val file = profileFile()
    val stream = file.startWrite()
    try {
        val output = DataOutputStream(stream)
        output.writeUTF(profile.name)
        output.writeUTF(profile.pet)
        output.writeBoolean(profile.photo != null)
        profile.photo?.let { check(it.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, output)) }
        output.flush()
        file.finishWrite(stream)
    } catch (error: Exception) {
        file.failWrite(stream)
        throw error
    }
}

@Composable
internal actual fun rememberPersonalProfile(): PersonalProfile? {
    val context = LocalContext.current.applicationContext
    LaunchedEffect(context) {
        profileLock.withLock {
            if (currentProfile == null) currentProfile = withContext(Dispatchers.IO) { context.readProfile() }
        }
    }
    return currentProfile
}

// Sample before decoding to limit memory even for large camera photos.
private fun Context.loadPortrait(uri: Uri): Bitmap {
    fun open() = requireNotNull(contentResolver.openInputStream(uri))
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    open().use { BitmapFactory.decodeStream(it, null, options) }
    require(options.outWidth > 0 && options.outHeight > 0)
    options.inJustDecodeBounds = false
    options.inSampleSize = 1
    while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize > 1536) {
        options.inSampleSize *= 2
    }
    val source = requireNotNull(open().use { BitmapFactory.decodeStream(it, null, options) })
    val orientation = try {
        open().use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1) }
    } catch (_: java.io.IOException) {
        1
    }
    val transform = Matrix().apply {
        when (orientation) {
            2 -> setScale(-1f, 1f)
            3 -> setRotate(180f)
            4 -> setScale(1f, -1f)
            5 -> { setRotate(90f); postScale(-1f, 1f) }
            6 -> setRotate(90f)
            7 -> { setRotate(-90f); postScale(-1f, 1f) }
            8 -> setRotate(-90f)
        }
    }
    val side = minOf(source.width, source.height)
    val square = Bitmap.createBitmap(source, (source.width - side) / 2, (source.height - side) / 2, side, side, transform, true)
    val target = minOf(side, 512)
    return Bitmap.createScaledBitmap(square, target, target, true)
}

@Composable
internal actual fun EditPersonalProfile(profile: PersonalProfile, onDismiss: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var pet by rememberSaveable { mutableStateOf(profile.pet) }
    var useSavedPhoto by rememberSaveable { mutableStateOf(profile.photo != null) }
    var uri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var portrait by remember(uri) { mutableStateOf(if (uri == null && useSavedPhoto) profile.photo else null) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { picked ->
        if (picked != null) uri = picked
    }
    LaunchedEffect(uri) {
        val selected = uri ?: return@LaunchedEffect
        error = null
        try {
            portrait = withContext(Dispatchers.IO) { context.loadPortrait(selected).asImageBitmap() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            uri = null
            error = "Couldn’t open this photo. Try another image."
        }
    }
    val busy = saving || (uri != null && portrait == null)
    val draft = PersonalProfile(name.trim(), pet, portrait)
    AlertDialog(
        modifier = glassDialogFrame(),
        containerColor = glassPanelColor(),
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Edit profile") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProfileBadge(draft, 88.dp, "Profile preview")
                TextButton(
                modifier = Modifier.glassDepth(CircleShape, raised = false),
                    enabled = !busy,
                    onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
                ) { Text("Choose photo") }
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 32) name = it },
                    modifier = Modifier.fillMaxWidth().glassDepth(RoundedCornerShape(12.dp), raised = false),
                    label = { Text("Display name") },
                    placeholder = { Text("Local profile") },
                    supportingText = { Text("${name.length}/32") },
                    enabled = !saving,
                    singleLine = true,
                )
                Text("Or pick an animal", style = MaterialTheme.typography.titleSmall)
                profilePets.chunked(4).forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { animal ->
                            val selected = portrait == null && pet == animal.name
                            Column(
                                modifier = Modifier.weight(1f).glassDepth(RoundedCornerShape(14.dp), raised = false).selectable(
                                    selected = selected,
                                    enabled = !busy,
                                    role = Role.RadioButton,
                                    onClick = {
                                        pet = animal.name
                                        useSavedPhoto = false
                                        uri = null
                                        portrait = null
                                        error = null
                                    },
                                ).padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                ProfileBadge(
                                    PersonalProfile(pet = animal.name),
                                    48.dp,
                                    animal.animal,
                                    if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier,
                                )
                                Text(animal.name, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                Text("Saved only on this device", style = MaterialTheme.typography.bodySmall)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.glassDepth(CircleShape, raised = false),
                enabled = !busy,
                onClick = {
                    saving = true
                    scope.launch {
                        try {
                            profileLock.withLock {
                                withContext(Dispatchers.IO) { context.writeProfile(draft) }
                                currentProfile = draft
                            }
                            onDismiss()
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            error = "Couldn’t save your profile. Please try again."
                        } finally {
                            saving = false
                        }
                    }
                },
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(modifier = Modifier.glassDepth(CircleShape, raised = false), enabled = !saving, onClick = onDismiss) { Text("Cancel") }
        },
    )
}
