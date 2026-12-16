package com.offgridmesh.vitconnect.mesh.gateway

import org.junit.Assert.assertTrue
import org.junit.Test

class GatewayDiagnosticsTest {

    private val both = QueryKind.entries.toSet()

    @Test
    fun reportsTheFirstThingInTheWay() {
        assertTrue(GatewayDiagnostics.describe(false, true, both).contains("OFF"))
        assertTrue(GatewayDiagnostics.describe(true, false, both).contains("no working internet"))
        assertTrue(GatewayDiagnostics.describe(true, true, emptySet()).contains("no API key"))
        assertTrue(GatewayDiagnostics.describe(true, true, both).contains("ACTIVE"))
    }

    @Test
    fun offTakesPriorityOverEverythingElse() {
        assertTrue(GatewayDiagnostics.describe(false, false, emptySet()).contains("OFF"))
    }

    @Test
    fun activeNamesWhatItCanDo() {
        val text = GatewayDiagnostics.describe(true, true, setOf(QueryKind.SEARCH))
        assertTrue(text.contains("Search"))
        assertTrue(!text.contains("Ask AI"))
    }

    @Test
    fun peersHintCoversZeroOneAndMany() {
        assertTrue(GatewayDiagnostics.peersHint(0).contains("No other phone"))
        assertTrue(GatewayDiagnostics.peersHint(1).startsWith("1 phone"))
        assertTrue(GatewayDiagnostics.peersHint(3).startsWith("3 phones"))
    }
}
