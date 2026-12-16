package com.offgridmesh.vitconnect.mesh.gateway

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SensitiveQueryGuardTest {

    private fun flagged(text: String) = assertNotNull("expected to be flagged: $text", SensitiveQueryGuard.check(text))
    private fun allowed(text: String) = assertNull("expected to be allowed: $text", SensitiveQueryGuard.check(text))

    @Test
    fun flagsEmailAddresses() {
        flagged("who is asha.k+vit@gmail.com")
        flagged("mail me at a@b.co")
    }

    @Test
    fun flagsLongNumbersHoweverTheyAreSpaced() {
        flagged("9876543210")
        flagged("call 98765 43210")
        flagged("1234-5678-9012")
        flagged("card 4111 1111 1111 1111")
    }

    @Test
    fun flagsRegistrationNumbers() {
        flagged("results for 21BCE1234")
        flagged("21bce1234 timetable")
    }

    @Test
    fun flagsPastedKeysAndTokens() {
        flagged("is gsk_abcdefghijklmnop valid")
        flagged("sk-ant-api03-abcdefgh")
        flagged("AIzaSyA1234567890abcdef")
        flagged("a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7f8")
    }

    @Test
    fun allowsOrdinaryQuestions() {
        allowed("capital of France")
        allowed("how does Bluetooth Low Energy work")
        allowed("Kotlin coroutines tutorial")
        allowed("Treaty of 1648 Westphalia")
        allowed("population of India 2024")
        allowed("what is 2 + 2")
        allowed("CS50 lecture 3 notes")
    }

    @Test
    fun theMessageExplainsWhyAndNeverEchoesTheSensitiveText() {
        val message = SensitiveQueryGuard.check("mail asha@vit.ac.in")!!
        assertNull(Regex("asha@vit").find(message)?.value)
        assertNotNull(Regex("email address").find(message))
    }
}
