package com.offgridmesh.vitconnect.mesh.gateway

/**
 * Plain-language explanation of whether this phone is currently acting as an internet gateway,
 * and if not, the first thing standing in the way. Shown on the Search screen so "nobody is
 * sharing" can be diagnosed on the phones themselves, without logs.
 *
 * The checks are in the same order [com.offgridmesh.vitconnect.mesh.MeshManager] applies them
 * when deciding whether to announce.
 */
object GatewayDiagnostics {

    fun describe(shareEnabled: Boolean, online: Boolean, kinds: Set<QueryKind>): String = when {
        !shareEnabled ->
            "Sharing is OFF on this phone, so it won't act as a gateway."
        !online ->
            "Sharing is ON, but this phone has no working internet. Wi-Fi that needs a login " +
                "page (campus or hotel Wi-Fi) counts as no internet until you sign in."
        kinds.isEmpty() ->
            "Sharing is ON, but no API key is saved. Tap the gear icon, paste a key, and press Save."
        else ->
            "Sharing is ACTIVE for ${kinds.joinToString(" and ") { it.label }}."
    }

    fun peersHint(peerCount: Int): String = when (peerCount) {
        0 -> "No other phone is connected in the mesh yet. Both phones need the app open, " +
            "Bluetooth and Location on, and all permissions granted."
        1 -> "1 phone connected in the mesh."
        else -> "$peerCount phones connected in the mesh."
    }
}
