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

package com.maxrave.simpmusic.ui.screen.home.analytics

import com.maxrave.simpmusic.ui.component.glassPanel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.maxrave.simpmusic.viewModel.AnalyticsUiState
import kotlinx.coroutines.launch

private data class Story(val title: String, val headline: String, val detail: String)

@Composable
internal fun PeriodRecap(state: AnalyticsUiState, modifier: Modifier) {
    val stats = state.stats.data ?: return
    val period = "${state.periodStart}  –  ${state.periodEnd}"
    var open by remember(period) { mutableStateOf(false) }
    Button(onClick = { open = true }, modifier = modifier.fillMaxWidth()) {
        Text("View my listening recap")
    }
    if (!open) return
    val minutes = stats.listenedSeconds / 60
    val duration = if (minutes == 0L) "${stats.listenedSeconds} sec" else "$minutes min"
    val change = state.previousStats?.listenedSeconds?.takeIf { it > 0 }?.let {
        val percent = (stats.listenedSeconds - it) * 100 / it
        "\n${if (percent > 0) "+" else ""}$percent% vs previous period"
    }.orEmpty()
    val tracks = state.topTracks.data.orEmpty().take(5)
    val artists = state.topArtists.data.orEmpty().take(5)
    val pages = buildList {
        add(Story("Time with music", duration, "${stats.plays} plays over ${stats.activeDays} active days$change"))
        if (tracks.isNotEmpty()) {
            add(Story("On repeat", tracks.first().second.title, "${tracks.first().first.playCount} plays"))
            add(Story("Most played", "Your tracks", tracks.mapIndexed { i, row -> "${i+1}.  ${row.second.title}" }.joinToString("\n")))
        }
        if (artists.isNotEmpty()) {
            add(Story("Most played", "Your artists", artists.mapIndexed { i, row -> "${i+1}.  ${row.second.name}" }.joinToString("\n")))
        }
        stats.busiestDay?.let {
            add(Story("Busiest day", it.toString(), "${stats.busiestDayPlays} plays that day"))
        }
        val peak = stats.playsByHour.indices.maxByOrNull { stats.playsByHour[it] }
        if (peak != null && stats.playsByHour[peak] > 0) {
            val mood = when (peak) {
                in 5..10 -> "Early bird"
                in 11..16 -> "Daytime listener"
                in 17..21 -> "Evening listener"
                else -> "Night owl"
            }
            add(Story("Your rhythm", mood, "Your busiest hour started at ${peak.toString().padStart(2, '0')}:00."))
        }
        add(Story("Listening summary", duration, "${stats.distinctTracks} tracks  •  ${stats.distinctArtists} artists\n${stats.newArtists} new artists\n${stats.activeDays} active days"))
    }
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    Dialog(onDismissRequest = { open = false }) {
        Surface(modifier = Modifier.glassPanel(MaterialTheme.shapes.extraLarge), shape = MaterialTheme.shapes.extraLarge) {
            Column(Modifier.fillMaxWidth().heightIn(max = 590.dp)) {
                Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${pager.currentPage+1} / ${pages.size}", Modifier.weight(1f))
                    TextButton(onClick = { open = false }) { Text("Close") }
                }
                HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { index ->
                    val slide = pages[index]
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                            .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.surface)))
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
                    ) {
                        Text(period, style = MaterialTheme.typography.labelMedium)
                        Text(slide.title.uppercase(), style = MaterialTheme.typography.labelLarge)
                        Text(slide.headline, style = MaterialTheme.typography.headlineLarge)
                        Text(slide.detail, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    TextButton(enabled = pager.currentPage > 0, onClick = {
                        scope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
                    }) { Text("Back") }
                    Button(onClick = {
                        if (pager.currentPage == pages.lastIndex) open = false
                        else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                    }) { Text(if (pager.currentPage == pages.lastIndex) "Done" else "Next") }
                }
            }
        }
    }
}
