package dev.dsh.webnative.ui.chat

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.dsh.webnative.data.BackendStatus
import dev.dsh.webnative.data.DshHistoryRecord
import dev.dsh.webnative.data.DshImageAttachment
import dev.dsh.webnative.data.DshProjectionSummary
import dev.dsh.webnative.data.DshSessionSummary

enum class PermissionMode(val label: String) {
    ReadOnly("仅可查看"),
    WorkspaceWrite("工作区内修改"),
    FullAccess("完全权限"),
    AutoReview("自动审查"),
}

/** Hosts without the experimental auto-review bundle expose only these three presets. */
internal val defaultPermissionModes = listOf(
    PermissionMode.ReadOnly,
    PermissionMode.WorkspaceWrite,
    PermissionMode.FullAccess,
)

enum class AppScreen { Chat, Home, Automation, Plugins, Settings, RightSidebar }

/**
 * One row in the conversation flow. `gapBefore` is the measured top margin
 * from the web flow list; it keeps the 390px visual rhythm data-driven while
 * the real DSH flow projection is still being wired in.
 */
@Immutable
sealed interface ChatTimelineItem {
    val id: String
    val gapBefore: Dp

    data class ProcessDone(
        override val id: String,
        val label: String,
        val atSeq: Long? = null,
        override val gapBefore: Dp = 0.dp,
    ) : ChatTimelineItem

    data class Assistant(
        override val id: String,
        val text: String,
        override val gapBefore: Dp = 0.dp,
    ) : ChatTimelineItem

    data class User(
        override val id: String,
        val text: String,
        val time: String,
        override val gapBefore: Dp = 0.dp,
    ) : ChatTimelineItem

    data class Stopped(
        override val id: String = "stopped",
        override val gapBefore: Dp = 16.dp,
    ) : ChatTimelineItem

    data class ProcessSummary(
        override val id: String,
        val label: String,
        override val gapBefore: Dp = 16.dp,
        val details: List<ToolCallDetail> = emptyList(),
    ) : ChatTimelineItem

    data class Error(
        override val id: String,
        val title: String,
        val message: String,
        override val gapBefore: Dp = 4.dp,
    ) : ChatTimelineItem
}

/** One raw tool call and its result, kept for the process-summary detail dialog. */
@Immutable
data class ToolCallDetail(
    val callId: String,
    val name: String,
    val arguments: String,
    val resultText: String? = null,
    val isError: Boolean = false,
    val images: List<DshImageAttachment> = emptyList(),
    val autoReviewDenied: Boolean = false,
    val autoReviewReason: String? = null,
)

/** The frozen 390×844 reference state captured as `docs/reference/screens/07-chat-dark.png`. */
object SampleChat {
    const val ANSWERS = "第一版范围\n" +
        "第一版想做到哪一步？\n" +
        "全部页面与功能一步到位\n" +
        "\n" +
        "工程位置\n" +
        "工程怎么起？我看到工作区里已有\n" +
        "Whaleness 原生工程（dsh-mobile-\n" +
        "src），但它是自有设计，并不是\n" +
        "DSH 网页手机版。\n" +
        "新建独立 Compose 工程（推荐）\n" +
        "\n" +
        "首屏验收\n" +
        "第一轮先对齐哪个画面？\n" +
        "聊天会话页（推荐）"

    const val TITLE = "用安卓原生复刻 dsh 手机端"
    const val GOAL_LABEL = "待继续的目标"
    const val GOAL_OBJECTIVE =
        "新建独立的 Kotlin + Jetpack Compose 原生 Android 工程，把当前 DSH 网页手机版的全部页面、视觉 UI、交互动效 1:1 复刻。"
    const val INPUT_PLACEHOLDER = "发消息或创建任务, / 调用指令, @ 文件或对话"
    const val NO_MODELS = "暂无可用模型"

    val timeline: List<ChatTimelineItem> = listOf(
        ChatTimelineItem.ProcessDone("turn-0-process", "已完成，用时 1秒"),
        ChatTimelineItem.Assistant("turn-0-greeting", "你好！有什么我可以帮你的吗？", gapBefore = 12.dp),
        ChatTimelineItem.User(
            id = "turn-0-user",
            text = "你可以把 dsh 网页的手机版用安卓原生的方式1:1复刻出来呢？前端视觉 ui 以及交互动效全部复刻出来呢？",
            time = "21:00",
            gapBefore = 12.dp,
        ),
        ChatTimelineItem.Stopped("turn-1-stopped", gapBefore = 16.dp),
        ChatTimelineItem.ProcessSummary(
            "turn-1-process",
            "执行了命令，已写入文件，已读取文件等",
            gapBefore = 16.dp,
        ),
        ChatTimelineItem.User(id = "turn-1-user", text = ANSWERS, time = "21:06", gapBefore = 12.dp),
        ChatTimelineItem.ProcessSummary(
            "turn-2-process",
            "执行了命令，已搜索代码，已写入文件等",
            gapBefore = 6.dp,
        ),
        ChatTimelineItem.Error(
            id = "turn-2-error",
            title = "任务已停止",
            message = "DSH 进程在本轮完成前退出（例如被强制结束、崩溃或关闭超时），重新启动后本轮已中止。未完成的工具调用结果未知。",
            gapBefore = 4.dp,
        ),
    )
}

@Immutable
data class ChatUiState(
    val title: String = SampleChat.TITLE,
    val timeline: List<ChatTimelineItem> = SampleChat.timeline,
    val historyRecords: List<DshHistoryRecord> = emptyList(),
    val sessions: List<DshSessionSummary> = emptyList(),
    val selectedSessionId: String? = null,
    val backendStatus: BackendStatus = BackendStatus.NotConfigured,
    val connectionDialogOpen: Boolean = false,
    val accountMenuOpen: Boolean = false,
    val historyLoading: Boolean = false,
    val historyError: String? = null,
    val projection: DshProjectionSummary? = null,
    val goalObjective: String? = null,
    val screen: AppScreen = AppScreen.Chat,
    val draft: String = "",
    val permission: PermissionMode = PermissionMode.WorkspaceWrite,
    val permissionMenuOpen: Boolean = false,
    val modelMenuOpen: Boolean = false,
    val availableModels: List<String> = emptyList(),
    val selectedModel: String? = null,
    val sidebarOpen: Boolean = false,
    val workspaceMenuOpen: Boolean = false,
    val modeMenuOpen: Boolean = false,
    val moreMenuOpen: Boolean = false,
    val selectedWorkspace: String = "默认工作区",
    val selectedMode: String = "标准模式",
    val goalId: String? = null,
    val goalRevision: Int = 0,
    val goalPhase: String? = null,
    val goalActivation: String? = null,
    val goalMaxRounds: Int = 0,
    val goalRoundsStarted: Int = 0,
) {
    companion object {
        /**
         * Real launch state: never show the frozen screenshot fixture while the
         * host is still loading. Only the startup overlay should be visible.
         */
        fun startup(): ChatUiState = ChatUiState(
            title = "",
            timeline = emptyList(),
            backendStatus = BackendStatus.Loading,
            historyLoading = true,
        )
    }

    val canSend: Boolean get() = draft.isNotBlank()

    fun withDraft(value: String): ChatUiState = copy(draft = value)

    fun selectSession(sessionId: String): ChatUiState {
        val changed = sessionId != selectedSessionId
        val chosen = sessions.firstOrNull { it.sessionId == sessionId }
        return copy(
            selectedSessionId = sessionId,
            screen = AppScreen.Chat,
            sidebarOpen = false,
            permissionMenuOpen = false,
            modelMenuOpen = false,
            workspaceMenuOpen = false,
            modeMenuOpen = false,
            moreMenuOpen = false,
            accountMenuOpen = false,
            title = if (changed) (chosen?.title ?: if (chosen?.blank == true) "新会话" else title) else title,
            goalObjective = if (changed) chosen?.goalObjective else goalObjective,
            projection = if (changed) null else projection,
            timeline = if (changed) emptyList() else timeline,
            historyRecords = if (changed) emptyList() else historyRecords,
            historyLoading = if (changed) true else historyLoading,
            historyError = if (changed) null else historyError,
            selectedModel = if (changed) null else selectedModel,
            goalId = if (changed) null else goalId,
            goalRevision = if (changed) 0 else goalRevision,
            goalPhase = if (changed) null else goalPhase,
            goalActivation = if (changed) null else goalActivation,
            goalMaxRounds = if (changed) 0 else goalMaxRounds,
            goalRoundsStarted = if (changed) 0 else goalRoundsStarted,
        )
    }

    /**
     * Mark the archived session stopped and, when it was active, move to the
     * next non-archived session (or Home when none remain). This prevents the
     * persisted selection from reopening an archived blank conversation.
     */
    fun afterArchivingSession(sessionId: String, archivedIds: List<String>): ChatUiState {
        val updatedSessions = sessions.map {
            if (it.sessionId == sessionId) it.copy(running = false) else it
        }
        val without = copy(sessions = updatedSessions)
        if (selectedSessionId != sessionId) return without
        val nextId = updatedSessions.firstOrNull {
            it.sessionId != sessionId && it.sessionId !in archivedIds
        }?.sessionId
        if (nextId != null) return without.selectSession(nextId)
        return without.copy(
            selectedSessionId = null,
            title = "",
            timeline = emptyList(),
            historyRecords = emptyList(),
            historyLoading = false,
            historyError = null,
            projection = null,
            goalObjective = null,
        ).openHome()
    }

    /**
     * Adopt a session list fetched by the host. When the selection changes,
     * drop any old (or SampleChat) timeline, projection, model and goal before
     * the selected session's real history is loaded.
     */
    fun adoptSessionList(fetched: List<DshSessionSummary>, selectedId: String?): ChatUiState {
        val chosen = fetched.firstOrNull { it.sessionId == selectedId }
        val changed = selectedId != selectedSessionId
        val reset = changed || selectedId == null
        return copy(
            sessions = fetched,
            selectedSessionId = selectedId,
            backendStatus = BackendStatus.Ready(fetched.size),
            title = chosen?.title?.takeIf { it.isNotBlank() } ?: if (reset) "" else title,
            goalObjective = chosen?.goalObjective ?: if (reset) null else goalObjective,
            timeline = if (reset) emptyList() else timeline,
            historyRecords = if (reset) emptyList() else historyRecords,
            historyLoading = if (reset) selectedId != null else historyLoading,
            historyError = if (reset) null else historyError,
            projection = if (reset) null else projection,
            selectedModel = if (reset) null else selectedModel,
            goalId = if (reset) null else goalId,
            goalRevision = if (reset) 0 else goalRevision,
            goalPhase = if (reset) null else goalPhase,
            goalActivation = if (reset) null else goalActivation,
            goalMaxRounds = if (reset) 0 else goalMaxRounds,
            goalRoundsStarted = if (reset) 0 else goalRoundsStarted,
        )
    }

    fun togglePermissionMenu(): ChatUiState =
        copy(
            permissionMenuOpen = !permissionMenuOpen,
            modelMenuOpen = false,
            workspaceMenuOpen = false,
            modeMenuOpen = false,
            moreMenuOpen = false,
        )

    fun selectPermission(mode: PermissionMode): ChatUiState =
        copy(permission = mode, permissionMenuOpen = false)

    fun toggleModelMenu(): ChatUiState =
        copy(
            modelMenuOpen = !modelMenuOpen,
            permissionMenuOpen = false,
            workspaceMenuOpen = false,
            modeMenuOpen = false,
            moreMenuOpen = false,
        )

    fun toggleWorkspaceMenu(): ChatUiState =
        copy(
            workspaceMenuOpen = !workspaceMenuOpen,
            permissionMenuOpen = false,
            modelMenuOpen = false,
            modeMenuOpen = false,
            moreMenuOpen = false,
        )

    fun toggleModeMenu(): ChatUiState =
        copy(
            modeMenuOpen = !modeMenuOpen,
            permissionMenuOpen = false,
            modelMenuOpen = false,
            workspaceMenuOpen = false,
            moreMenuOpen = false,
        )

    fun toggleMoreMenu(): ChatUiState =
        copy(
            moreMenuOpen = !moreMenuOpen,
            permissionMenuOpen = false,
            modelMenuOpen = false,
            workspaceMenuOpen = false,
            modeMenuOpen = false,
        )

    fun selectWorkspace(workspace: String): ChatUiState =
        copy(selectedWorkspace = workspace, workspaceMenuOpen = false)

    fun selectMode(mode: String): ChatUiState =
        copy(selectedMode = mode, modeMenuOpen = false)

    fun toggleSidebar(): ChatUiState =
        if (sidebarOpen) closeSidebar()
        else copy(
            sidebarOpen = true,
            permissionMenuOpen = false,
            modelMenuOpen = false,
            workspaceMenuOpen = false,
            modeMenuOpen = false,
            moreMenuOpen = false,
        )

    fun closeSidebar(): ChatUiState = copy(sidebarOpen = false, accountMenuOpen = false)

    fun openHome(): ChatUiState = copy(
        screen = AppScreen.Home,
        sidebarOpen = false,
        permissionMenuOpen = false,
        modelMenuOpen = false,
        workspaceMenuOpen = false,
        modeMenuOpen = false,
        moreMenuOpen = false,
        accountMenuOpen = false,
    )

    fun openChat(): ChatUiState = copy(
        screen = AppScreen.Chat,
        sidebarOpen = false,
        permissionMenuOpen = false,
        modelMenuOpen = false,
        workspaceMenuOpen = false,
        modeMenuOpen = false,
        moreMenuOpen = false,
        accountMenuOpen = false,
    )

    fun openAutomation(): ChatUiState = copy(
        screen = AppScreen.Automation,
        sidebarOpen = false,
        permissionMenuOpen = false,
        modelMenuOpen = false,
        workspaceMenuOpen = false,
        modeMenuOpen = false,
        moreMenuOpen = false,
        accountMenuOpen = false,
    )

    fun openPlugins(): ChatUiState = copy(
        screen = AppScreen.Plugins,
        sidebarOpen = false,
        permissionMenuOpen = false,
        modelMenuOpen = false,
        workspaceMenuOpen = false,
        modeMenuOpen = false,
        moreMenuOpen = false,
        accountMenuOpen = false,
    )

    fun openRightSidebar(): ChatUiState = copy(
        screen = AppScreen.RightSidebar,
        sidebarOpen = false,
        accountMenuOpen = false,
        permissionMenuOpen = false,
        modelMenuOpen = false,
        workspaceMenuOpen = false,
        modeMenuOpen = false,
        moreMenuOpen = false,
    )

    fun openAccountMenu(): ChatUiState = copy(
        accountMenuOpen = true,
        permissionMenuOpen = false,
        modelMenuOpen = false,
        workspaceMenuOpen = false,
        modeMenuOpen = false,
        moreMenuOpen = false,
    )

    fun openSettings(): ChatUiState = copy(
        screen = AppScreen.Settings,
        sidebarOpen = false,
        accountMenuOpen = false,
        permissionMenuOpen = false,
        modelMenuOpen = false,
        workspaceMenuOpen = false,
        modeMenuOpen = false,
        moreMenuOpen = false,
    )

    fun selectModel(model: String): ChatUiState =
        copy(selectedModel = model, modelMenuOpen = false, permissionMenuOpen = false)

    fun dismissMenus(): ChatUiState = copy(
        permissionMenuOpen = false,
        modelMenuOpen = false,
        workspaceMenuOpen = false,
        modeMenuOpen = false,
        moreMenuOpen = false,
    )

    /**
     * Submitting without a model opens the model picker (the reference shows
     * "暂无可用模型"). Once a model is selected the draft becomes a local turn.
     */
    fun submit(time: String): ChatUiState {
        if (draft.isBlank()) return this
        if (selectedModel == null) return copy(
            modelMenuOpen = true,
            permissionMenuOpen = false,
            workspaceMenuOpen = false,
            modeMenuOpen = false,
            moreMenuOpen = false,
        )
        val next = ChatTimelineItem.User(
            id = "local-${timeline.size}",
            text = draft.trimEnd(),
            time = time,
            gapBefore = 16.dp,
        )
        return copy(timeline = timeline + next, draft = "", modelMenuOpen = false)
    }
}

/**
 * Goal strip label from the durable phase + process-local activation.
 * Mirrors the reference `goal` locale: active armed = 进行中的目标,
 * active disarmed = 待继续的目标, paused = 已暂停的目标, blocked = 受阻的目标.
 */
fun goalStripLabel(phase: String?, activation: String?): String = when (phase) {
    "active" -> if (activation == "disarmed") "待继续的目标" else "进行中的目标"
    "paused" -> "已暂停的目标"
    "blocked" -> "受阻的目标"
    else -> "待继续的目标"
}

/** Whether the strip's toggle shows Resume (play) instead of Pause. Legacy sample state stays Resume. */
fun goalShowsResume(phase: String?, activation: String?): Boolean = when (phase) {
    "active" -> activation == "disarmed"
    "paused", "blocked" -> true
    else -> true
}

/** The reference disables the toggle for an active goal until activation has been read. */
fun goalToggleEnabled(phase: String?, activation: String?, pending: Boolean = false): Boolean =
    !pending && !(phase == "active" && activation == null)
