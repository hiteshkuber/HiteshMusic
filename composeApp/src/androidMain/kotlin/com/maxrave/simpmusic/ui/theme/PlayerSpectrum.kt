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

import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontFamily
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.audiofx.Visualizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.maxrave.simpmusic.ui.component.SettingItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.*

private var style by mutableIntStateOf(-1)
private val modes = listOf("Off", "Spectrum bars", "Mirrored spectrum", "Waveform")

@Composable
private fun spectrumMode(context: Context): Int =
    if (style >= 0) style else context.getSharedPreferences("spectrum", 0).getInt("mode", 0).coerceIn(modes.indices)

@Composable
internal actual fun SpectrumSettings() {
    val context = LocalContext.current
    val current = spectrumMode(context)
    fun select(value: Int) {
        context.getSharedPreferences("spectrum", 0).edit().putInt("mode", value).apply()
        style = value
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) select(1) else {
            select(0)
            Toast.makeText(context, "Audio permission is required for visualization", Toast.LENGTH_SHORT).show()
        }
    }
    SettingItem(
        title = "Audio visualizer",
        subtitle = modes[current] + " · Tap to change. Android requires microphone access for playback visualization.",
        smallSubtitle = true,
        onClick = {
            val next = (current + 1) % modes.size
            if (next != 0 && context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                request.launch(Manifest.permission.RECORD_AUDIO)
            } else select(next)
        },
    )
}

@Composable
internal actual fun PlayerSpectrum(session: () -> Int) {
    val context = LocalContext.current
    val mode = spectrumMode(context)
    if (mode == 0 || context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) return
    val owner = LocalLifecycleOwner.current
    val latest by rememberUpdatedState(session)
    var levels by remember(mode) { mutableStateOf(FloatArray(40)) }
    LaunchedEffect(owner, mode) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (isActive) {
                val id = latest()
                if (id <= 0) {
                    delay(300)
                    continue
                }
                var effect: Visualizer? = null
                try {
                    val capture = Visualizer(id)
                    effect = capture
                    val bytes = ByteArray(Visualizer.getCaptureSizeRange().last())
                    check(capture.setCaptureSize(bytes.size) == Visualizer.SUCCESS)
                    check(capture.setEnabled(true) == Visualizer.SUCCESS)
                    while (isActive && id == latest()) {
                        val result = if (mode == 3) capture.getWaveForm(bytes) else capture.getFft(bytes)
                        check(result == Visualizer.SUCCESS)
                        val old = levels
                        levels = FloatArray(old.size) { i ->
                            if (mode == 3) {
                                ((bytes[i * bytes.size / old.size].toInt() and 255) - 128) / 128f
                            } else {
                                fun bin(n: Int) = (bytes.size / 2.0).pow(n.toDouble() / old.size).toInt()
                                val first = bin(i)
                                var peak = 0f
                                for (k in first until max(first + 1, bin(i + 1)).coerceAtMost(bytes.size / 2)) {
                                    peak = max(peak, hypot(bytes[2*k].toFloat(), bytes[2*k+1].toFloat()))
                                }
                                max(old[i] * .78f, (ln(1f + peak) / 4f).coerceAtMost(1f))
                            }
                        }
                        delay(40)
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (_: Exception) {
                    Toast.makeText(context, "Visualizer unavailable for this audio output", Toast.LENGTH_SHORT).show()
                    break
                } finally {
                    effect?.release()
                }
            }
        }
    }
    val color = MaterialTheme.colorScheme.primary.copy(alpha = .8f)
    Box(Modifier.fillMaxSize().navigationBarsPadding(), contentAlignment = Alignment.BottomCenter) {
        Canvas(Modifier.fillMaxWidth(.8f).height(22.dp)) {
            val step = size.width / levels.size
            val mid = size.height / 2
            levels.forEachIndexed { i, v ->
                val x = (i + .5f) * step
                if (mode == 3 && i > 0) {
                    drawLine(color, Offset(x-step, mid*(1-levels[i-1])), Offset(x, mid*(1-v)), 2.dp.toPx())
                } else if (mode != 3 && v > .01f) {
                    val bottom = if (mode == 1) size.height else mid * (1+v)
                    drawLine(color, Offset(x, bottom), Offset(x, bottom-size.height*v), step*.52f, StrokeCap.Round)
                }
            }
        }
    }
}
