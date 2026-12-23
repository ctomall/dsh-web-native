package dev.dsh.webnative.ui.chat

import dev.dsh.webnative.data.DshHistoryRecord
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoReviewDenialTest {
    @Test
    fun normalizesReviewerReasonAndFallsBackForMissingText() {
        assertNull(normalizeAutoReviewReason(null))
        assertNull(normalizeAutoReviewReason(" \n "))
        assertEquals("reviewer reason", normalizeAutoReviewReason("  reviewer\nreason  "))
        assertEquals("line one line two", normalizeAutoReviewReason("line one\r\nline two"))
        assertEquals("工具未执行。原因：Auto review 未授权此次操作", autoReviewDenialOutput(null))
        assertEquals("工具未执行。原因：unsafe write", autoReviewDenialOutput("unsafe\nwrite"))
    }

    @Test
    fun recognizesDenialIdentityAndReplacesGenericErrorOutputInExports() {
        assertTrue(isAutoReviewDenied("AutoReviewDeniedError", "AUTO_REVIEW_DENIED"))
        assertFalse(isAutoReviewDenied("Error", "AUTO_REVIEW_DENIED"))
        assertFalse(isAutoReviewDenied("AutoReviewDeniedError", "OTHER"))
        assertFalse(isAutoReviewDenied(null, null))
        val detail = ToolCallDetail(
            "call-1",
            "bash",
            "{}",
            resultText = "raw host denial",
            isError = true,
            autoReviewDenied = true,
            autoReviewReason = "unsafe\nwrite",
        )
        val exported = toolDetailsAsText(listOf(detail))
        assertTrue(exported.startsWith("bash（Auto review 已拒绝）"))
        assertTrue(exported.contains("结果：\n工具未执行。原因：unsafe write"))
        assertFalse(exported.contains("raw host denial"))

        val ordinary = ToolCallDetail("c2", "read", "not json", "permission denied by host", isError = true)
        assertFalse(ordinary.autoReviewDenied)
        assertTrue(toolDetailsAsText(listOf(ordinary)).contains("read（失败）"))
    }

    @Test
    fun readsStructuredDenialFromRootToolResultRecord() {
        val error = JSONObject()
            .put("name", "AutoReviewDeniedError")
            .put("code", "AUTO_REVIEW_DENIED")
            .put("reason", "unsafe\nwrite")
        val message = JSONObject()
            .put("toolCallId", "call-1")
            .put("content", JSONArray().put(JSONObject().put("type", "text").put("text", "raw host denial")))
            .put("isError", true)
        val detail = submitTurn(
            toolCall("call-1", "bash", "{}"),
            DshHistoryRecord(
                3,
                1100,
                "tool/result",
                JSONObject().put("message", message).put("error", error),
            ),
        ).single()
        assertTrue(detail.isError)
        assertTrue(detail.autoReviewDenied)
        assertEquals("unsafe\nwrite", detail.autoReviewReason)
        assertFalse(toolDetailsAsText(listOf(detail)).contains("raw host denial"))
    }

    @Test
    fun deniesOnlyMatchingStructuredCodeAndDegradesNonStringReason() {
        val error = JSONObject()
            .put("name", "AutoReviewDeniedError")
            .put("code", "AUTO_REVIEW_DENIED")
            .put("reason", 42)
        val message = JSONObject()
            .put("toolCallId", "call-1")
            .put("content", JSONArray().put(JSONObject().put("type", "text").put("text", "raw")))
            .put("isError", true)
        val denied = submitTurn(
            toolCall("call-1", "bash", "{}"),
            DshHistoryRecord(3, 1100, "tool/result", JSONObject().put("message", message).put("error", error)),
        ).single()
        assertTrue(denied.autoReviewDenied)
        assertNull(denied.autoReviewReason)

        val otherCode = submitTurn(
            toolCall("call-2", "bash", "{}"),
            DshHistoryRecord(
                3,
                1100,
                "tool/result",
                JSONObject().put("message", message.put("toolCallId", "call-2"))
                    .put("error", JSONObject(error.toString()).put("code", "SOMETHING_ELSE")),
            ),
        ).single()
        assertFalse(otherCode.autoReviewDenied)
        assertNull(otherCode.autoReviewReason)
    }

    @Test
    fun mapsPtcInnerResultAndItsStructuredDenial() {
        val error = JSONObject()
            .put("name", "AutoReviewDeniedError")
            .put("code", "AUTO_REVIEW_DENIED")
            .put("reason", "high risk")
        val inner = JSONObject()
            .put("parentCallId", "root-1")
            .put("subCallId", "inner-1")
            .put("name", "bash")
            .put("arguments", JSONObject().put("command", "echo inner"))
            .put("content", JSONArray().put(JSONObject().put("type", "text").put("text", "raw inner denial")))
            .put("isError", true)
            .put("error", error)
        val details = submitTurn(
            toolCall("root-1", "run_code", "{\"code\":\"tools.bash(...)\"}"),
            DshHistoryRecord(3, 1050, "tool/ptc-dispatch", inner),
            DshHistoryRecord(
                4,
                1100,
                "tool/result",
                JSONObject().put(
                    "message",
                    JSONObject().put("toolCallId", "root-1")
                        .put("content", JSONArray().put(JSONObject().put("type", "text").put("text", "outer done")))
                        .put("isError", false),
                ),
            ),
        )
        assertEquals(listOf("root-1", "inner-1"), details.map { it.callId })
        val innerDetail = details.single { it.callId == "inner-1" }
        assertEquals("bash", innerDetail.name)
        assertTrue(innerDetail.arguments.contains("echo inner"))
        assertEquals("raw inner denial", innerDetail.resultText)
        assertTrue(innerDetail.isError)
        assertTrue(innerDetail.autoReviewDenied)
        assertEquals("high risk", innerDetail.autoReviewReason)
        assertTrue(toolDetailsAsText(listOf(innerDetail)).contains("bash（Auto review 已拒绝）"))
    }

    @Test
    fun requiresIsErrorFlagBeforeLocalizingStructuredDenial() {
        val error = JSONObject()
            .put("name", "AutoReviewDeniedError")
            .put("code", "AUTO_REVIEW_DENIED")
            .put("reason", "should not claim denial")
        val rootMessage = JSONObject()
            .put("toolCallId", "call-1")
            .put("content", JSONArray().put(JSONObject().put("type", "text").put("text", "normal output")))
            .put("isError", false)
        val root = submitTurn(
            toolCall("call-1", "bash", "{}"),
            DshHistoryRecord(
                3,
                1100,
                "tool/result",
                JSONObject().put("message", rootMessage).put("error", error),
            ),
        ).single()
        assertFalse(root.isError)
        assertFalse(root.autoReviewDenied)
        assertNull(root.autoReviewReason)
        assertEquals("normal output", root.resultText)

        val innerData = JSONObject()
            .put("parentCallId", "root-1")
            .put("subCallId", "inner-1")
            .put("name", "bash")
            .put("arguments", "{}")
            .put("content", JSONArray().put(JSONObject().put("type", "text").put("text", "inner normal output")))
            .put("isError", false)
            .put("error", error)
        val inner = submitTurn(
            toolCall("root-1", "run_code", "{}"),
            DshHistoryRecord(3, 1050, "tool/ptc-dispatch", innerData),
        ).single { it.callId == "inner-1" }
        assertFalse(inner.isError)
        assertFalse(inner.autoReviewDenied)
        assertNull(inner.autoReviewReason)
    }

    private fun toolCall(callId: String, name: String, arguments: String) = DshHistoryRecord(
        2,
        1000,
        "tool/call",
        JSONObject().put("callId", callId).put("name", name).put("arguments", arguments),
    )

    private fun submitTurn(vararg rest: DshHistoryRecord): List<ToolCallDetail> {
        val records = listOf(DshHistoryRecord(1, 900, "turn/start", JSONObject().put("turn", 1))) + rest
        return buildTimelineFromHistory(records)
            .filterIsInstance<ChatTimelineItem.ProcessSummary>()
            .flatMap { it.details }
    }
}
