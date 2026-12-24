package com.jomenglish.app.data

import java.security.MessageDigest
import java.security.SecureRandom

/** The parent's PIN. Only a salted hash is saved, so the digits can't be read from the phone's backup file. */
object ParentPin {
    const val LENGTH = 4

    fun isValid(pin: String) = pin.length == LENGTH && pin.all { it in '0'..'9' }

    /** What is saved on the phone: "salt:hash". */
    fun encode(pin: String, salt: String = newSalt()): String = "$salt:${hash(salt, pin)}"

    fun matches(pin: String, saved: String): Boolean {
        val salt = saved.substringBefore(':', "")
        return salt.isNotEmpty() && saved == encode(pin, salt)
    }

    private fun newSalt() = ByteArray(16).also { SecureRandom().nextBytes(it) }.hex()

    private fun hash(salt: String, pin: String) =
        MessageDigest.getInstance("SHA-256").digest("$salt$pin".toByteArray()).hex()

    private fun ByteArray.hex() = joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
}

/** Makes a child who guesses wait: [WAIT_MS] after every [TRIES] wrong PINs. */
class PinTries {
    private var wrong = 0
    private var lockedUntil = 0L

    fun waitMs(now: Long): Long = (lockedUntil - now).coerceAtLeast(0)

    fun missed(now: Long) {
        wrong++
        if (wrong % TRIES == 0) lockedUntil = now + WAIT_MS
    }

    fun reset() {
        wrong = 0
        lockedUntil = 0
    }

    companion object {
        const val TRIES = 5
        const val WAIT_MS = 30_000L
    }
}
