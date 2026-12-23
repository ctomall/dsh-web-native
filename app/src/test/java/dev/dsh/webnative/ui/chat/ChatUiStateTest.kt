package dev.dsh.webnative.ui.chat

import dev.dsh.webnative.data.DshSessionSummary
import dev.dsh.webnative.data.BackendStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private fun archivedTestSummary(id: String, title: String) = DshSessionSummary(
    sessionId = id, title = title, cwd = null, updatedAt = 0, running = false,
    blank = false, agentPreset = null, goalObjective = null,
)

class ChatUiStateTest {
    @Test
    fun typingEnablesSendAndKeepsText() {
        val state = ChatUiState().withDraft("你好，测试输入")
        assertEquals("你好，测试输入", state.draft)
        assertTrue(state.canSend)
    }

    @Test
    fun blankDraftCannotSubmit() {
        val state = ChatUiState().withDraft("   ")
        assertFalse(state.canSend)
        assertEquals(state, state.submit("21:30"))
    }

    @Test
    fun submitWithoutModelOpensModelMenuAndKeepsDraft() {
        val state = ChatUiState().withDraft("hello").submit("21:30")
        assertTrue(state.modelMenuOpen)
        assertEquals("hello", state.draft)
        assertEquals(SampleChat.timeline.size, state.timeline.size)
    }

    @Test
    fun selectingPermissionClosesMenuAndUpdatesPermission() {
        val open = ChatUiState().togglePermissionMenu()
        assertTrue(open.permissionMenuOpen)
        val picked = open.selectPermission(PermissionMode.FullAccess)
        assertEquals(PermissionMode.FullAccess, picked.permission)
        assertFalse(picked.permissionMenuOpen)
    }

    @Test
    fun menusAreMutuallyExclusiveAndDismiss() {
        val permission = ChatUiState().togglePermissionMenu()
        val model = permission.toggleModelMenu()
        assertTrue(model.modelMenuOpen)
        assertFalse(model.permissionMenuOpen)
        assertFalse(model.dismissMenus().modelMenuOpen)
        assertFalse(model.dismissMenus().permissionMenuOpen)
    }

    @Test
    fun sidebarTogglesAndClosesMenus() {
        val opened = ChatUiState().togglePermissionMenu().toggleSidebar()
        assertTrue(opened.sidebarOpen)
        assertFalse(opened.permissionMenuOpen)
        assertFalse(opened.modelMenuOpen)
        assertFalse(opened.toggleSidebar().sidebarOpen)
    }

    @Test
    fun newChatOpensHomeAndSessionOpensChat() {
        val home = ChatUiState().toggleSidebar().openHome()
        assertEquals(AppScreen.Home, home.screen)
        assertFalse(home.sidebarOpen)
        val chat = home.openChat()
        assertEquals(AppScreen.Chat, chat.screen)
        assertFalse(chat.sidebarOpen)
    }

    @Test
    fun automationOpensFromSidebarAndClosesOverlays() {
        val state = ChatUiState().toggleSidebar().togglePermissionMenu().openAutomation()
        // togglePermissionMenu resets sidebar? just verify the resulting screen/popover state
        assertEquals(AppScreen.Automation, state.screen)
        assertFalse(state.sidebarOpen)
        assertFalse(state.moreMenuOpen)
    }

    @Test
    fun pluginsOpensFromSidebarAndClosesOverlays() {
        val state = ChatUiState().toggleSidebar().openPlugins()
        assertEquals(AppScreen.Plugins, state.screen)
        assertFalse(state.sidebarOpen)
        assertFalse(state.moreMenuOpen)
    }

    @Test
    fun accountMenuOpensSettingsAndCloseSidebarClearsMenu() {
        val menu = ChatUiState().toggleSidebar().openAccountMenu()
        assertTrue(menu.accountMenuOpen)
        assertFalse(menu.closeSidebar().accountMenuOpen)
        val settings = menu.openSettings()
        assertEquals(AppScreen.Settings, settings.screen)
        assertFalse(settings.accountMenuOpen)
        assertFalse(settings.sidebarOpen)
    }

    @Test
    fun homeWorkspaceAndModeMenusSelectAndStayMutuallyExclusive() {
        val workspaceOpen = ChatUiState().toggleWorkspaceMenu()
        assertTrue(workspaceOpen.workspaceMenuOpen)
        val selected = workspaceOpen.selectWorkspace("erp")
        assertEquals("erp", selected.selectedWorkspace)
        assertFalse(selected.workspaceMenuOpen)

        val modeOpen = selected.toggleModeMenu()
        assertTrue(modeOpen.modeMenuOpen)
        assertFalse(modeOpen.workspaceMenuOpen)
        val modeSelected = modeOpen.selectMode("聊天模式")
        assertEquals("聊天模式", modeSelected.selectedMode)
        assertFalse(modeSelected.modeMenuOpen)
    }

    @Test
    fun moreMenuIsExclusiveAndDismisses() {
        val open = ChatUiState().togglePermissionMenu().toggleMoreMenu()
        assertTrue(open.moreMenuOpen)
        assertFalse(open.permissionMenuOpen)
        assertFalse(open.dismissMenus().moreMenuOpen)
        assertFalse(open.toggleSidebar().moreMenuOpen)
    }

    @Test
    fun selectSessionUpdatesIdAndClosesSidebar() {
        val selected = ChatUiState().toggleSidebar().selectSession("session-123")
        assertEquals("session-123", selected.selectedSessionId)
        assertFalse(selected.sidebarOpen)
    }

    @Test
    fun selectingDifferentSessionClearsTimelineAndUpdatesTitle() {
        fun summary(id: String, title: String) = DshSessionSummary(
            sessionId = id, title = title, cwd = null, updatedAt = 0, running = false,
            blank = false, agentPreset = null, goalObjective = null,
        )
        val base = ChatUiState(
            sessions = listOf(summary("a", "会话 A"), summary("b", "会话 B")),
            selectedSessionId = "a",
            projection = dev.dsh.webnative.data.DshProjectionSummary(
                null, null, 1, 1, 0, 0, 0, 0, 0, 0, 0, null,
            ),
        )
        val switched = base.selectSession("b")
        assertEquals("b", switched.selectedSessionId)
        assertEquals("会话 B", switched.title)
        assertTrue(switched.timeline.isEmpty())
        assertTrue(switched.projection == null)
        assertTrue(switched.historyLoading)

        val same = base.selectSession("a")
        assertEquals(SampleChat.timeline, same.timeline)
        assertEquals(base.projection, same.projection)
        assertFalse(same.historyLoading)
    }

    @Test
    fun submitWithSelectedModelAppendsUserMessageAndClearsDraft() {
        val state = ChatUiState()
            .withDraft("新的一条消息\n")
            .selectModel("demo-model")
            .submit("21:31")
        assertEquals("", state.draft)
        assertEquals(SampleChat.timeline.size + 1, state.timeline.size)
        val appended = state.timeline.last() as ChatTimelineItem.User
        assertEquals("新的一条消息", appended.text)
        assertEquals("21:31", appended.time)
    }

    @Test
    fun switchingSessionResetsSelectedModelButKeepingSameSessionPreservesIt() {
        val state = ChatUiState(selectedSessionId = "a").selectModel("demo-model")
        assertEquals("demo-model", state.selectedModel)
        assertEquals("demo-model", state.selectSession("a").selectedModel)
        assertEquals(null, state.selectSession("b").selectedModel)
    }

    @Test
    fun goalStripLabelFollowsPhaseAndActivation() {
        assertEquals("进行中的目标", goalStripLabel("active", "armed"))
        assertEquals("待继续的目标", goalStripLabel("active", "disarmed"))
        assertEquals("已暂停的目标", goalStripLabel("paused", null))
        assertEquals("受阻的目标", goalStripLabel("blocked", null))
        assertEquals("待继续的目标", goalStripLabel(null, null))
    }

    @Test
    fun goalToggleShowsResumeOrPauseMatchingPhase() {
        assertFalse(goalShowsResume("active", "armed"))
        assertTrue(goalShowsResume("active", "disarmed"))
        assertTrue(goalShowsResume("paused", null))
        assertTrue(goalShowsResume("blocked", null))
        assertTrue(goalToggleEnabled("paused", null))
        assertTrue(goalToggleEnabled("active", "armed"))
        // Active goal without a live activation read keeps the toggle disabled (web parity).
        assertFalse(goalToggleEnabled("active", null))
        assertFalse(goalToggleEnabled("active", "armed", pending = true))
        assertFalse(goalToggleEnabled("paused", null, pending = true))
    }

    @Test
    fun switchingSessionClearsGoalActivation() {
        val base = ChatUiState(selectedSessionId = "a", goalActivation = "armed")
        assertEquals("armed", base.selectSession("a").goalActivation)
        assertEquals(null, base.selectSession("b").goalActivation)
    }

    @Test
    fun startupStateHasNoFakeStoppedConversationOrGoal() {
        val startup = ChatUiState.startup()
        assertTrue(startup.timeline.isEmpty())
        assertTrue(startup.sessions.isEmpty())
        assertEquals("", startup.title)
        assertEquals(null, startup.goalObjective)
        assertEquals(BackendStatus.Loading, startup.backendStatus)
        assertTrue(startup.historyLoading)
    }

    @Test
    fun adoptingFirstSessionDropsSampleChatTimelineAndError() {
        fun summary(id: String, title: String) = DshSessionSummary(
            sessionId = id, title = title, cwd = null, updatedAt = 0, running = false,
            blank = false, agentPreset = null, goalObjective = null,
        )
        val oldSample = ChatUiState()
        assertTrue(oldSample.timeline.any { it is ChatTimelineItem.Error })
        val adopted = oldSample.adoptSessionList(listOf(summary("s1", "真实会话")), "s1")
        assertEquals("s1", adopted.selectedSessionId)
        assertEquals("真实会话", adopted.title)
        assertTrue(adopted.timeline.isEmpty())
        assertTrue(adopted.historyRecords.isEmpty())
        assertTrue(adopted.historyLoading)
        assertEquals(null, adopted.historyError)
        assertEquals(null, adopted.selectedModel)
        assertEquals(BackendStatus.Ready(1), adopted.backendStatus)
    }

    @Test
    fun adoptingEmptySessionListDoesNotLeavePendingLoadingOrGoal() {
        val adopted = ChatUiState().adoptSessionList(emptyList(), null)
        assertEquals(null, adopted.selectedSessionId)
        assertEquals("", adopted.title)
        assertTrue(adopted.timeline.isEmpty())
        assertEquals(null, adopted.goalObjective)
        assertFalse(adopted.historyLoading)
    }

    @Test
    fun archivingSelectedSessionMovesToNextActiveSession() {
        val sessions = listOf(archivedTestSummary("a", "会话 A"), archivedTestSummary("b", "会话 B"), archivedTestSummary("c", "会话 C"))
        val state = ChatUiState(sessions = sessions, selectedSessionId = "b", title = "会话 B")
        val next = state.afterArchivingSession("b", listOf("a", "b"))
        assertEquals("c", next.selectedSessionId)
        assertEquals("会话 C", next.title)
        assertTrue(next.timeline.isEmpty())
        assertFalse(next.sidebarOpen)
        assertFalse(next.sessions.first { it.sessionId == "b" }.running)
    }

    @Test
    fun archivingNonSelectedSessionKeepsSelectionAndArchivingLastReturnsHome() {
        val sessions = listOf(archivedTestSummary("a", "会话 A"), archivedTestSummary("b", "会话 B"))
        val state = ChatUiState(sessions = sessions, selectedSessionId = "a", title = "会话 A")
        val untouched = state.afterArchivingSession("b", listOf("b"))
        assertEquals("a", untouched.selectedSessionId)
        assertEquals("会话 A", untouched.title)
        val last = state.afterArchivingSession("a", listOf("a", "b"))
        assertEquals(null, last.selectedSessionId)
        assertEquals("", last.title)
        assertTrue(last.timeline.isEmpty())
        assertFalse(last.historyLoading)
    }

    @Test
    fun mapsPermissionModesToHostCommandArgumentValues() {
        assertEquals("read-only", permissionModeToWire(PermissionMode.ReadOnly))
        assertEquals("workspace-write", permissionModeToWire(PermissionMode.WorkspaceWrite))
        assertEquals("danger-full-access", permissionModeToWire(PermissionMode.FullAccess))
        assertEquals("auto", permissionModeToWire(PermissionMode.AutoReview))
        assertEquals(PermissionMode.ReadOnly, permissionModeFromWire("read-only"))
        assertEquals(PermissionMode.WorkspaceWrite, permissionModeFromWire("workspace-write"))
        assertEquals(PermissionMode.FullAccess, permissionModeFromWire("danger-full-access"))
        assertEquals(PermissionMode.AutoReview, permissionModeFromWire("auto"))
        assertEquals(null, permissionModeFromWire("future-unknown-preset"))
        assertEquals(
            listOf(PermissionMode.ReadOnly, PermissionMode.WorkspaceWrite, PermissionMode.FullAccess),
            defaultPermissionModes,
        )
    }
}
