package com.jomenglish.app.audio

import android.speech.SpeechRecognizer
import org.junit.Assert.assertEquals
import org.junit.Test

class HeardTest {
    @Test fun aRecogniserThatStopsAtOnceIsNotTheChildsFault() {
        for (error in 1..15) {
            assertEquals("$error", Heard.Failed, Heard.ofError(error, null, false))
            assertEquals("$error", Heard.Failed, Heard.ofError(error, 300, true))
        }
    }

    @Test fun aFaultAfterAWhileIsStillAFault() {
        assertEquals(Heard.Failed, Heard.ofError(SpeechRecognizer.ERROR_NETWORK, 4000, true))
    }

    @Test fun silenceIsNotScored() {
        assertEquals(Heard.Nothing, Heard.ofError(SpeechRecognizer.ERROR_SPEECH_TIMEOUT, 5000, false))
        assertEquals(Heard.Nothing, Heard.ofError(SpeechRecognizer.ERROR_NO_MATCH, 5000, false))
    }

    @Test fun speechThatWasNotUnderstoodIsAGoodTry() {
        assertEquals(Heard.Words(emptyList()), Heard.ofError(SpeechRecognizer.ERROR_NO_MATCH, 3000, true))
    }
}
