package com.ipvio.stream

import android.content.Context

/** Classic Cartoons (NEONGRID 0.6): curated 70s, 80s and 90s catalog in assets, matched like [BlackCinemaLogic]. */
object ClassicCartoons {
    /** Category ids of assets/classic_cartoons.json in display order, with their row titles. */
    val CATEGORIES: List<Pair<String, String>> = listOf(
        "SAT" to "Saturday Morning", "ACT" to "Action & Adventure", "COM" to "Comedy & Slapstick",
        "FAM" to "Family & Friends", "AFT" to "After-School Favorites", "SUP" to "Superheroes",
        "TOY" to "Toys to TV", "MOV" to "Cartoon Movies"
    )

    @Volatile private var cache: List<BlackCinemaLogic.Entry>? = null

    fun catalog(c: Context): List<BlackCinemaLogic.Entry> = cache ?: synchronized(this) {
        cache ?: runCatching {
            BlackCinemaLogic.parse(c.applicationContext.assets.open("classic_cartoons.json").bufferedReader(Charsets.UTF_8).use { it.readText() })
        }.getOrDefault(emptyList()).also { cache = it }
    }
}
