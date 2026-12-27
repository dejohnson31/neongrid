package com.ipvio.stream

/** NEONGRID Lite mode: rules for saved categories (without Android, testable). */
object LiteRules {
    /** A saved category older than this is updated when it is opened. */
    const val MAX_AGE = 24L * 60 * 60 * 1000

    /**
     * May a new answer with [new] titles replace a saved copy with [old] titles (0 = nothing saved)?
     * An empty answer, or one that lost more than half, is treated as a provider problem.
     */
    fun accept(old: Int, new: Int): Boolean = new > 0 && new * 2 >= old
}
