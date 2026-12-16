package com.offgridmesh.vitconnect.mesh.gateway

/**
 * Stops obviously sensitive text from leaving the phone as a search / AI question.
 *
 * A gateway has to read a question to answer it, and the question is then sent on to a public
 * service (Wikipedia, Groq, ...) from a stranger's phone and internet connection. Encryption
 * protects it in transit across the mesh but cannot hide it from those two endpoints, so the only
 * real protection is not sending it. This is a safety net for common slips (pasting a phone
 * number, an email, a registration number or an API key), not a promise to catch everything.
 */
object SensitiveQueryGuard {

    private val EMAIL = Regex("""[\w.+-]+@[\w-]+\.[\w.-]+""")

    // 10+ digits, allowing spaces or dashes between them: phone, Aadhaar, card and account numbers.
    private val LONG_NUMBER = Regex("""(?:\d[ -]?){10,}""")

    // VIT-style registration number, e.g. 21BCE1234.
    private val REGISTRATION_NUMBER = Regex("""\b\d{2}[A-Za-z]{3}\d{4}\b""")

    // Pasted secrets: well-known key prefixes, or one long unbroken token.
    private val KEY_PREFIX = Regex("""\b(?:gsk_|sk-|AIza|ghp_|gho_)\S{8,}""")
    private val LONG_TOKEN = Regex("""\b[A-Za-z0-9_\-]{32,}\b""")

    /** Returns a short, user-facing reason if [text] looks sensitive, or null if it looks fine. */
    fun check(text: String): String? = when {
        EMAIL.containsMatchIn(text) -> "an email address"
        KEY_PREFIX.containsMatchIn(text) || LONG_TOKEN.containsMatchIn(text) -> "what looks like a password or API key"
        LONG_NUMBER.containsMatchIn(text) -> "a long number (phone, ID or card number?)"
        REGISTRATION_NUMBER.containsMatchIn(text) -> "what looks like a registration number"
        else -> null
    }?.let {
        "This looks like it contains $it. Questions are read by whichever phone answers them and " +
            "sent on to a public service, so leave personal details out."
    }
}
