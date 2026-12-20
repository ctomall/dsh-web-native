package dev.dsh.webnative.ui.plugins

import org.junit.Assert.assertEquals
import org.junit.Test

class PluginInstallOptionsTest {
    @Test
    fun approvedBuildsSplitsTrimsAndDeduplicates() {
        assertEquals(
            listOf("esbuild", "sharp", "@scope/with-build"),
            parseApprovedBuilds(" esbuild, sharp\n, esbuild ,, @scope/with-build, "),
        )
    }

    @Test
    fun approvedBuildsEmptyInputProducesNoOptions() {
        assertEquals(emptyList<String>(), parseApprovedBuilds("  , \n , "))
    }
}
