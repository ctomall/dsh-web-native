package dev.dsh.webnative.ui.sidebar

import org.junit.Assert.assertEquals
import org.junit.Test

class SidebarSessionOrderTest {
    private fun item(id: String) = SidebarSessionItem(id, id, running = false)

    @Test
    fun pinnedSessionsComeFirstInPinnedOrderAndArchivedAreHidden() {
        val sessions = listOf(item("a"), item("b"), item("c"), item("d"))
        val ordered = orderSidebarSessions(sessions, pinnedSessionIds = listOf("d", "b"), archivedSessionIds = listOf("c"))
        assertEquals(listOf("d", "b", "a"), ordered.map { it.id })
    }

    @Test
    fun archivedSessionsAreListedSeparatelyFromOriginalSessions() {
        val sessions = listOf(item("a"), item("b"), item("c"))
        assertEquals(listOf("c"), archivedSidebarSessions(sessions, listOf("c", "missing")).map { it.id })
        // An archived id that is not loaded in session/list is simply absent.
        assertEquals(emptyList<String>(), archivedSidebarSessions(sessions, listOf("missing")).map { it.id })
        // Archived sessions never reappear in the live list.
        assertEquals(listOf("a"), orderSidebarSessions(sessions, emptyList(), listOf("b", "c")).map { it.id })
    }

    @Test
    fun unknownPinnedIdsAreIgnoredAndUnlistedOrderIsKept() {
        val sessions = listOf(item("a"), item("b"))
        assertEquals(listOf("b", "a"), orderSidebarSessions(sessions, listOf("ghost", "b"), emptyList()).map { it.id })
    }
}
