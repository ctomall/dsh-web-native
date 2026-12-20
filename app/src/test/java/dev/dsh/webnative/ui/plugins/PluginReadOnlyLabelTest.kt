package dev.dsh.webnative.ui.plugins

import org.junit.Assert.assertEquals
import org.junit.Test

class PluginReadOnlyLabelTest {
    @Test
    fun explainsKnownReadOnlyReasons() {
        assertEquals("只读 · 需管理权限", pluginReadOnlyLabel("management-required"))
        assertEquals("只读 · 不可寻址", pluginReadOnlyLabel("unaddressable"))
    }

    @Test
    fun unknownOrMissingReasonFallsBackToGenericReadOnly() {
        assertEquals("只读", pluginReadOnlyLabel(null))
        assertEquals("只读", pluginReadOnlyLabel("future-reason"))
    }
}
