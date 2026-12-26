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

package com.maxrave.simpmusic.ui.theme

import com.maxrave.simpmusic.ui.component.glassDialogAction
import com.maxrave.simpmusic.ui.component.glassPanelColor
import com.maxrave.simpmusic.ui.component.glassDialogFrame
import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontFamily
import android.content.Context
import android.graphics.Typeface
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.ui.platform.LocalContext
import com.maxrave.simpmusic.ui.component.SettingItem
import java.io.File
import kotlinx.coroutines.*

private data class Preview(val file: File, val family: FontFamily, val name: String, val temporary: Boolean)

private fun Context.preferences() = getSharedPreferences("custom_fonts", Context.MODE_PRIVATE)
private fun Context.fontDirectory() = File(filesDir, "custom_fonts")
private fun Context.selectedFile(): File? {
    val key = preferences().getString("active", null) ?: return null
    return File(fontDirectory(), key).takeIf { it.isFile }
}

private fun File.readFamily() = FontFamily(requireNotNull(Typeface.Builder(this).build()))

private var revision by mutableIntStateOf(0)
private var loadedRevision = -1
private var loadedFamily: FontFamily? = null

@Composable
internal actual fun importedFamily(): FontFamily? {
    val current = revision
    if (loadedRevision != current) {
        val file = LocalContext.current.selectedFile()
        loadedFamily = runCatching { file?.readFamily() }.getOrNull()
        loadedRevision = current
    }
    return loadedFamily
}

@Composable
internal actual fun FontPicker(onApply: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) { context.preferences() }
    val directory = remember(context) { context.fontDirectory() }
    val active = remember(revision) { context.selectedFile() }
    val saved = remember(revision) {
        directory.listFiles().orEmpty().filter { it.isFile && it.extension == "font" }
            .sortedBy { prefs.getString(it.name, it.name) }
    }
    fun message(text: String) = Toast.makeText(context, text, Toast.LENGTH_LONG).show()
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<Preview?>(null) }
    var busy by remember { mutableStateOf(false) }
    fun errorMessage() = Toast.makeText(context, "Choose a valid TTF or OTF file under 20 MB", Toast.LENGTH_LONG).show()
    DisposableEffect(pending) {
        val file = pending?.takeIf { it.temporary }?.file
        onDispose { file?.delete() }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            var scratch: File? = null
            try {
                pending = withContext(Dispatchers.IO) {
                    val temp = File.createTempFile("preview", ".font", context.cacheDir)
                    scratch = temp
                    val name = runCatching {
                        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                            ?.use { if (it.moveToFirst()) it.getString(0) else null }
                    }.getOrNull()?.take(70)?.trim().orEmpty().ifBlank { "Imported font" }
                    requireNotNull(context.contentResolver.openInputStream(uri)).use { input ->
                        temp.outputStream().use { output ->
                            val buffer = ByteArray(8192)
                            var total = 0
                            while (true) {
                                val n = input.read(buffer)
                                if (n < 0) break
                                total += n
                                require(total <= 20 * 1024 * 1024)
                                output.write(buffer, 0, n)
                            }
                        }
                    }
                    val signature = temp.inputStream().buffered().use { java.io.DataInputStream(it).readInt() }
                    require(signature == 0x00010000 || signature == 0x4F54544F)
                    Preview(temp, temp.readFamily(), name, true)
                }
                scratch = null
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                errorMessage()
            } finally {
                scratch?.delete()
                busy = false
            }
        }
    }
    SettingItem(
        title = "Custom font",
        subtitle = if (busy) "Reading font…" else "Preview and import a TTF or OTF file",
        onClick = { if (!busy) picker.launch(arrayOf("*/*")) },
    )
    if (active != null) {
        SettingItem(title = "Restore Poppins", subtitle = "Keep saved fonts", onClick = {
            prefs.edit().remove("active").apply()
            revision++
            onApply()
        })
    }
    saved.forEach { file ->
        val name = prefs.getString(file.name, null) ?: "Imported font"
        SettingItem(
            title = name,
            subtitle = if (active == file) "Selected custom font" else "Preview or remove",
            onClick = {
                runCatching { Preview(file, file.readFamily(), name, false) }
                    .onSuccess { pending = it }
                    .onFailure { message("Unable to open this font") }
            },
        )
    }
    pending?.let { preview ->
        AlertDialog(
            modifier = glassDialogFrame(),
            containerColor = glassPanelColor(),
            onDismissRequest = { pending = null },
            title = { Text(preview.name) },
            text = { Text("Your music, your way.\nAa Bb Cc  •  0123456789\nNow playing", fontFamily = preview.family) },
            confirmButton = {
                TextButton(modifier = glassDialogAction(), onClick = {
                    val target = if (preview.temporary) {
                        directory.mkdirs()
                        File(directory, "${java.util.UUID.randomUUID()}.font")
                    } else preview.file
                    if (preview.temporary && !preview.file.renameTo(target)) {
                        message("Could not save the font. Check available storage.")
                        return@TextButton
                    }
                    prefs.edit().putString(target.name, preview.name).putString("active", target.name).apply()
                    revision++
                    onApply()
                    pending = null
                }) { Text("Apply") }
            },
            dismissButton = {
                if (!preview.temporary) {
                    TextButton(modifier = glassDialogAction(), onClick = {
                        if (preview.file.delete()) {
                            val editor = prefs.edit().remove(preview.file.name)
                            if (active == preview.file) editor.remove("active")
                            editor.apply()
                            revision++
                        } else message("Could not remove this font")
                        pending = null
                    }) { Text("Remove") }
                }
                TextButton(modifier = glassDialogAction(), onClick = { pending = null }) { Text("Cancel") }
            },
        )
    }
}
