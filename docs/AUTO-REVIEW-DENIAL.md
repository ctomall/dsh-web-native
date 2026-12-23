# Auto review 拒绝的结构化本地化呈现（v0.568.0，第 457/570 轮）

- 参考来源：`dsh-client-ui-tool` 的 `deriveAutoReviewDenial` / `auto-review-denial.ts` / `GenericToolCard`，以及 `dsh-client-ui-chat/conversation-nodes/tool.ts`：
  - durable `tool/result` 的 `data.error`（不是 message.error）里有 `{ name: 'AutoReviewDeniedError', code: 'AUTO_REVIEW_DENIED', reason?: string }`；
  - 仅当 `isError` 且 name/code 两者匹配才识别为拒绝；reason 非 string 或缺失→无理由回退；
  - 参考中文：summary `Auto review 已拒绝`；output `工具未执行。原因：{reason}`；fallback `Auto review 未授权此次操作`；reason 显示前 trim，并把 CR/LF/U+2028/U+2029 连串归一成单个空格。
- 实现：
  - `ToolCallDetail` 新增 `autoReviewDenied=false`、`autoReviewReason:String?=null`（默认值，不影响既有构造）。
  - `DshHistoryMapper` 在 `tool/result` 填充 detail 时取 `record.data.optJSONObject("error")`；`isAutoReviewDenied(name,code)` 纯函数识别；reason 仅接受 JSON string（`opt(...) as? String`），其它置 null。
  - ChatScreen 新增 `normalizeAutoReviewReason` / `autoReviewDenialOutput`；`toolDetailsAsText` 与 ToolCallDetailCard 的失败徽标、结果标签、结果文本：匹配拒绝时显示红色 `Auto review 已拒绝` 徽标、`结果` 标签、本地化 `工具未执行。原因：…`，不再用原始 Host denial 文本；普通 isError 仍是 `失败` / `错误输出` / 原文。
- 单测新增 `AutoReviewDenialTest.kt` 2 个测试函数（总 141→143）：
  - reason trim/换行归一/null-空白回退/output 回退；
  - `isAutoReviewDenied` name/code 双匹配与不匹配、`toolDetailsAsText` 拒绝详情输出本地化且不含 raw host denial；普通失败保留 `read（失败）`。
  - 尝试构造 JSON 记录单测时发现 JVM 的 org.json 是 Android stub（not mocked），已改为纯身份 helper 与 synthetic ToolCallDetail 单测，没有新增测试依赖。
- 验证：143 单测、assembleDebug/lintDebug通过。Harness 重启导致 emulator-5556 消失，重新启动 pocket AVD（-port 5556 -no-snapshot-save）并恢复 `adb reverse tcp:53999 tcp:53999`、安装最终 debug；`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**。
- 限制：本轮 Host experimental auto-review bundle 仍禁用，未实际制造/读取 AutoReviewDenied 真机记录，也没有拒绝截图；设备端只验证无回归。真实 JSON 映射依赖参考源码的 `event.data.error` 形状与本轮 helper；嵌套 PTC inner result 的拒绝（tool/ptc-dispatch）尚未映射。当前 app 的呈现位于「工具调用详情」Dialog 与导出文本，不从主时间线单工具行直接显示；参考的每工具专用行尚未实现。`AutoReviewFailedError`（reviewer 技术失败）仍按普通错误原文显示。复制详情文本使用同一本地化版本。

## v0.569.0 第 458 轮：补上 PTC inner `tool/ptc-dispatch` 的工具详情/拒绝映射

- 参考 `dsh-client-ui-chat/conversation-nodes/tool.ts` 的 `childResult`：PTC 内层工具结果事件类型为 `tool/ptc-dispatch`，data 带 `subCallId`、`parentCallId`、`name`、`arguments`、`content`、`isError`、`error?`（与根 tool/result 的 error 同结构）和 `meta`。
- DshHistoryMapper 新增 `"tool/ptc-dispatch"` 分支：
  - 仅当 `subCallId`/`name` 非空；把 inner result 直接登记到当前 turn 的 `tools` map（以 `subCallId` 为键）；
  - `arguments` 若已是 String 用原文，否则 `toString()`（对象格式）；contentText/contentImages 复用根结果解析；
  - isError 用 data.isError；结构化 error 同样经 `isAutoReviewDenied(name,code)` 与 `reason as? String`，因此 inner AutoReviewDeniedError 会在工具详情 Dialog/导出文本本地化显示「Auto review 已拒绝」+「工具未执行。原因：…」；
  - 不处理 `tool/ptc-dispatch-start`（尚无结果），也不建父子树/嵌套缩进；当前呈现是把 inner result 作为同一 ProcessSummary details 的额外扁平项（callId=subCallId）。
- 本轮只有编译/代码路径推断，没有新增单测（Android org.json JVM stub 不适合直接构造记录；现有143个测试函数不变）；143单测、assembleDebug/lintDebug通过。
- 真机回归：安装新 build→重启→`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**；现有参考会话中没有 `tool/ptc-dispatch` 记录（扫描 0 条），也未重新启用 Host auto-review bundle，因此 PTC inner 结果/嵌套拒绝的 UI 仍未真机触发验证。
- 限制：无 parent/child 关系或嵌套 UI（扁平列在根调用之后，按事件出现顺序）；`tool/ptc-dispatch-start` 不显示进行中项；非 String arguments 转 JSONObject.toString 的排版可能不如参考 jsonArguments；此轮仍无真实 PTC 记录/截图。

## v0.582.0 第 471 轮：用真实 JVM org.json 补根结果/PTC 结构化拒绝的 mapper 单测

- 问题：此前 Android JVM stub 的 `org.json.JSONObject` 直接抛 `not mocked`，v0.568/v0.569 的真实 JSON 映射分支只能靠编译+自造 DTO 测试。本轮在 `app/build.gradle.kts` 的 `testImplementation` 新增 `org.json:json:20231013`（仅 JVM 测试解析，不进 APK）；Gradle 成功解析且现有测试通过。
- 新增 3 个测试函数（总数 **143→146**），在 `AutoReviewDenialTest` 构造真实 `DshHistoryRecord` + JSON：
  - `readsStructuredDenialFromRootToolResultRecord`：turn/start→tool/call→tool/result(message isError，content raw)→mapper 读 `data.error`；断言 autoReviewDenied=true/reason=`unsafe\nwrite`，导出文本不包含 raw host denial，包含本地化输出；
  - `deniesOnlyMatchingStructuredCodeAndDegradesNonStringReason`：同 name/code 但 reason=number 42 → denied=true、autoReviewReason=null（显示 fallback）；name 匹配但 code 换成 SOMETHING_ELSE → denied=false/reason=null（按普通错误）；
  - `mapsPtcInnerResultAndItsStructuredDenial`：root tool/call→tool/ptc-dispatch(inner subCallId/name/arguments对象/content/error)/root tool/result→mapper details 依次含 root-1、inner-1；inner name=bash、arguments 含 echo inner、result raw、isError=true、autoReviewDenied=true、reason=high risk；工具详情导出显示 `bash（Auto review 已拒绝）`。
- 仅测试依赖/测试代码，不改 app 行为；真实 Host auto-review bundle 仍禁用，未制造实际 AutoReviewDenied 记录或设备截图；这些是 mapper/导出格式的 JVM 真 JSON 单元验收。
- 限制：测试使用手写 synthetic records，不代表 Host 真实 dump；非 String arguments 的 toString 排版、PTC dispatch-start/subCalls 嵌套、AutoReviewFailedError、设备 TalkBack 等仍未覆盖。

## v0.586.0 第 475 轮：按参考要求把拒绝识别限制在 isError=true，补真 JSON 回归

- 复核参考 `deriveAutoReviewDenial(block)`：先要求 `block.isError` 为真，再检查 error.name/code。此前 native mapper 仅按 `data.error` 的 name/code 匹配，若某条正常 `isError=false` 的记录带同名 error 对象会被误判成 Auto review 拒绝。本轮修正。
- `DshHistoryMapper` 两处：
  - root `tool/result`：先 `val isError = message.optBoolean("isError", false)`，`autoReviewDenied = isError && isAutoReviewDenied(name,code)`；detail.isError 复用该变量；
  - PTC inner `tool/ptc-dispatch`：`val isError = data.optBoolean("isError", false)` 同样 gate，detail.isError 复用。
- 新增 JVM 真 JSON 测试 `requiresIsErrorFlagBeforeLocalizingStructuredDenial`（`AutoReviewDenialTest`，**总测试146→147**）：
  - root 正常结果 message.isError=false + 带 AutoReviewDeniedError/AUTO_REVIEW_DENIED 的 data.error → isError=false、autoReviewDenied=false、reason=null、resultText 仍 normal output；
  - PTC inner isError=false + error 同结构 → 同样不识别拒绝；确保只有真正错误结果才本地化成「Auto review 已拒绝」。
- 验证：147 单测、assembleDebug/lintDebug通过；ROLE-AUDIT PASSED；安装 build→重启→`node tools\\ui-smoke.mjs`→16 PASS行/exit0。未新增截图；Host auto-review bundle仍禁用，没有真实 denial 记录；此前3个真JSON测试继续通过。
- 限制同前：synthetic records 真 JSON 单测不等于 Host 真实拒绝；AutoReviewFailedError 仍普通错误原文；PTC dispatch-start/嵌套树未实现。
