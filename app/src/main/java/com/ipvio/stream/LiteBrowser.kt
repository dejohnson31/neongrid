package com.ipvio.stream

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/**
 * NEONGRID Lite mode (Fire TV Stick and other low-memory devices): instead of loading every movie and series,
 * the viewer picks one category; only that category is downloaded and kept in memory.
 */
@Composable
fun LiteBrowser() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var movieCats by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var seriesCats by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    LaunchedEffect(Unit) {
        // Saved category lists first, so the last category opens without waiting for the provider
        movieCats = PlaylistStore.liteSavedCats(ctx, true)
        seriesCats = PlaylistStore.liteSavedCats(ctx, false)
        val hadSaved = movieCats.isNotEmpty()
        if (!hadSaved) {
            movieCats = PlaylistStore.liteCats(ctx, true)
            seriesCats = PlaylistStore.liteCats(ctx, false)
        }
        // NEONGRID: load movies automatically on open - the last category used, or a default movie category.
        if (PlaylistStore.liteVod.isEmpty() && !PlaylistStore.liteBusy) {
            val last = PlaylistStore.liteLast(ctx)
            when {
                last != null && last.first && last.second in movieCats -> PlaylistStore.liteLoad(ctx, true, last.second, movieCats)
                last != null && !last.first && last.second in seriesCats -> PlaylistStore.liteLoad(ctx, false, last.second, seriesCats)
                else -> {
                    val pick = movieCats.entries
                        .filterNot { it.value.contains("adult", true) || it.value.contains("xxx", true) }
                        .sortedWith(compareBy({ !it.value.startsWith("Movie", true) }, { it.value.lowercase() }))
                        .firstOrNull()
                    if (pick != null) PlaylistStore.liteLoad(ctx, true, pick.key, movieCats)
                }
            }
        }
        if (hadSaved) {
            movieCats = PlaylistStore.liteCats(ctx, true)
            seriesCats = PlaylistStore.liteCats(ctx, false)
        }
    }
    Column(Modifier.fillMaxWidth().padding(start = 24.dp, top = 24.dp, end = 24.dp)) {
        Text("Lite mode: choose a category to load movies or series", color = Tok.TextHi, fontSize = 16.sp)
        val failed = PlaylistStore.liteFailed
        val status = when {
            PlaylistStore.liteBusy && PlaylistStore.liteLabel != null -> "Showing ${PlaylistStore.liteLabel}. Checking the provider …"
            PlaylistStore.liteBusy -> "Loading category …"
            failed != null && failed.third -> "Could not update. Showing your saved copy."
            failed != null -> "Could not load that category."
            PlaylistStore.liteLabel != null -> "Loaded: ${PlaylistStore.liteLabel} (${PlaylistStore.liteVod.size} titles). Open Movies or Series on the left."
            else -> "This device has limited memory, so one category is loaded at a time."
        }
        Text(status, color = Tok.TextMid, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
        if (failed != null && !PlaylistStore.liteBusy) {
            SmallPill("Retry") {
                scope.launch {
                    PlaylistStore.liteLoad(ctx, failed.first, failed.second, if (failed.first) movieCats else seriesCats, force = true)
                }
            }
        }
        CatRow("Movies", movieCats) { id -> scope.launch { PlaylistStore.liteLoad(ctx, true, id, movieCats) } }
        CatRow("Series", seriesCats) { id -> scope.launch { PlaylistStore.liteLoad(ctx, false, id, seriesCats) } }
    }
}

@Composable
private fun CatRow(title: String, cats: Map<String, String>, onPick: (String) -> Unit) {
    if (cats.isEmpty()) return
    Text(title, color = Tok.TextMid, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp, bottom = 6.dp))
    val sorted = remember(cats) { cats.entries.sortedBy { it.value.lowercase() } }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(sorted, key = { it.key }) { e -> SmallPill(e.value) { onPick(e.key) } }
    }
}
