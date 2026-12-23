package com.ipvio.stream

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/** NEONGRID: "Tonight in Sports" row on Home. Live games and games starting in the next hours, favorites first. Testable without Android. */
object SportTonightLogic {
    /** Upcoming games count when they start within [aheadSec] (default 6 h). */
    fun pick(games: List<SportData.Game>, nowSec: Long, isFav: (SportData.Game) -> Boolean, popularity: (SportData.Game) -> Int,
             aheadSec: Long = 6 * 3600L, max: Int = 20): List<SportData.Game> =
        games.asSequence()
            .filter { !it.solo && (it.state == 1 || (it.state == 0 && it.start in (nowSec - 900)..(nowSec + aheadSec))) }
            .distinctBy { it.key }
            .sortedWith(compareBy({ if (isFav(it)) 0 else 1 }, { if (it.state == 1) 0 else 1 }, { popularity(it) }, { it.start }))
            .take(max)
            .toList()
}

object SportTonight {
    /** Today's team games of all active leagues (cached by [SportData]; event sports such as golf are left out of the row). */
    suspend fun load(): List<SportData.Game> = coroutineScope {
        val today = SportData.ymd(0, General.zone())
        SportLeagues.enabled().filter { it.kind == SportData.KIND_TEAM }
            .map { l -> async { runCatching { SportData.fetch(l, today, 120_000) }.getOrDefault(emptyList()) } }
            .awaitAll().flatten()
    }

    fun popularity(g: SportData.Game): Int = SportData.POPULAR.indexOf(g.league).let { if (it < 0) 99 else it }
}
