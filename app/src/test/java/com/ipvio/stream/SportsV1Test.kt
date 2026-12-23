package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** NEONGRID 0.6: sports lineup, Tonight row, Classic Cartoons catalog and matching of series. */
class SportsV1Test {
    @Test fun lineupIsUsFirstAndDropsNhlF1Cricket() {
        assertEquals(listOf("NFL", "College Football", "NBA", "College Basketball", "MLB", "College Baseball", "Futbol", "UFC", "Golf", "Tennis"),
            SportData.SPORTS.map { it.label })
        val names = SportData.LEAGUES.map { it.name }
        for (gone in listOf("NHL", "Formel 1", "Cricket")) assertFalse(gone, gone in names)
        for (l in listOf("MLS", "Liga MX", "World Cup", "College Baseball", "College Football · SEC", "College Basketball · SEC")) assertTrue(l, l in names)
        // Every league belongs to a sport of the lineup, every popular competition exists
        for (l in SportData.LEAGUES) assertTrue(l.name, SportData.SPORTS.any { it.key == l.sport })
        for (p in SportData.POPULAR) assertTrue(p, SportData.league(p) != null)
    }

    @Test fun secAndTop25ShareThePathButNotTheScoreboardKey() {
        val sec = SportData.league("College Football · SEC")!!
        val top = SportData.league("College Football · Top 25")!!
        assertEquals(sec.path, top.path)
        assertTrue(sec.id != top.id)
        assertEquals(SportData.LEAGUES.size, SportData.LEAGUES.map { it.id }.toSet().size)
    }

    private fun team(n: String) = SportData.Team(n, n, "", null, null, false)
    private fun game(id: String, league: String, state: Int, start: Long, home: String = "A$id") =
        SportData.Game(id, league, "", start, state, "", team(home), team("B$id"))

    @Test fun tonightKeepsLiveAndSoonFavoritesFirst() {
        val now = 1_000_000L
        val games = listOf(
            game("far", "NBA", 0, now + 9 * 3600),       // too late
            game("done", "NBA", 2, now - 3600),         // finished
            game("soon", "MLS", 0, now + 3600),
            game("live", "NFL", 1, now - 1800),
            game("fav", "Liga MX", 0, now + 7200, home = "Atlanta Hawks")
        )
        val r = SportTonightLogic.pick(games, now, { it.home.name == "Atlanta Hawks" }, { SportTonight.popularity(it) })
        assertEquals(listOf("fav", "live", "soon"), r.map { it.id })
    }

    @Test fun cartoonCatalogParsesAndCoversTheThreeDecades() {
        val f = listOf(File("src/main/assets/classic_cartoons.json"), File("app/src/main/assets/classic_cartoons.json")).first { it.exists() }
        val cat = BlackCinemaLogic.parse(f.readText())
        assertTrue(cat.size >= 120)
        val decades = cat.map { it.decade }.toSet()
        for (d in listOf(1970, 1980, 1990)) assertTrue("$d", d in decades)
        assertTrue(cat.all { it.year <= 1999 })
        val ids = ClassicCartoons.CATEGORIES.map { it.first }.toSet()
        for (e in cat) for (c in e.cats) assertTrue(e.title + " " + c, c in ids)
    }

    @Test fun cartoonsMatchSeriesToo() {
        val tc = BlackCinemaLogic.Entry("ThunderCats", 1985, listOf("ACT"))
        val s = Item(id = "s1", kind = Kind.SERIES, title = "EN - ThunderCats", year = 1985, url = "http://x/s1", logo = null, group = "Kids")
        assertTrue(BlackCinemaLogic.match(listOf(tc), listOf(s)).isEmpty())   // default: movies only (Black Cinema)
        assertEquals("s1", BlackCinemaLogic.match(listOf(tc), listOf(s), setOf(Kind.SERIES, Kind.MOVIE)).single().item.id)
    }
}
