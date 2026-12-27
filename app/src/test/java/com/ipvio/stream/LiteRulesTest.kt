package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiteRulesTest {
    @Test fun emptyAnswerNeverReplaces() {
        assertFalse(LiteRules.accept(0, 0))
        assertFalse(LiteRules.accept(100, 0))
    }
    @Test fun firstAnswerIsAccepted() = assertTrue(LiteRules.accept(0, 1))
    @Test fun halfOrMoreIsAccepted() {
        assertTrue(LiteRules.accept(100, 50))
        assertTrue(LiteRules.accept(100, 130))
    }
    @Test fun bigDropKeepsSavedCopy() = assertFalse(LiteRules.accept(100, 49))
}
