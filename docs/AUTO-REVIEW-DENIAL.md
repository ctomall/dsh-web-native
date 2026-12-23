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
