package com.jomenglish.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentPinTest {

    @Test fun onlyFourDigitsAreAPin() {
        assertTrue(ParentPin.isValid("0042"))
        listOf("", "123", "12345", "12a4").forEach { assertFalse(it, ParentPin.isValid(it)) }
    }

    @Test fun savedPinMatchesOnlyItself() {
        val saved = ParentPin.encode("0042")
        assertTrue(ParentPin.matches("0042", saved))
        assertFalse(ParentPin.matches("0043", saved))
        assertFalse(ParentPin.matches("0042", ""))
        assertNotEquals("each save has its own salt", saved, ParentPin.encode("0042"))
    }

    @Test fun fiveWrongPinsMeanAWait() {
        val tries = PinTries()
        repeat(4) { tries.missed(now = 1_000) }
        assertEquals(0, tries.waitMs(now = 1_000))
        tries.missed(now = 1_000)
        assertEquals(PinTries.WAIT_MS, tries.waitMs(now = 1_000))
        assertEquals(0, tries.waitMs(now = 1_000 + PinTries.WAIT_MS))
        tries.reset()
        assertEquals(0, tries.waitMs(now = 1_000))
    }
}
