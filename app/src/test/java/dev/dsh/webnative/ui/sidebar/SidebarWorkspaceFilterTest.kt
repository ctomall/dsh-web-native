package dev.dsh.webnative.ui.sidebar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SidebarWorkspaceFilterTest {
    private val sessions = listOf(
        SidebarSessionItem("a", "A", cwd = "C:\\Work\\Default"),
        SidebarSessionItem("b", "B", cwd = "c:/work/default/"),
        SidebarSessionItem("c", "C", cwd = "C:/Other"),
        SidebarSessionItem("d", "D"),
    )

    @Test
    fun matchesWindowsBackslashesForwardSlashesTrailingSlashAndCase() {
        assertEquals(
            listOf("a", "b"),
            sidebarSessionsForWorkspace(sessions, "c:/WORK/default/").map { it.id },
        )
    }

    @Test
    fun blankPathsAndSessionsWithoutCwdNeverMatch() {
        assertTrue(sidebarSessionsForWorkspace(sessions, null).isEmpty())
        assertTrue(sidebarSessionsForWorkspace(sessions, "  ").isEmpty())
        assertFalse(sameSidebarWorkspacePath(null, null))
        assertFalse(sameSidebarWorkspacePath("", "/"))
        assertEquals(listOf("c"), sidebarSessionsForWorkspace(sessions, "C:/Other").map { it.id })
    }
}
