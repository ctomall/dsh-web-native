# DSH Web Native 状态（第 110 轮）

前一份：docs/STATUS-90.md / REQUIREMENTS-95.md。本轮记录 v0.98–v0.106 的主要新增。

## 新增

- v0.98.0：工作区文件搜索 truncated/incomplete 提示 + log（真机搜索 a→512 matches truncated=true）。
- v0.99.0：打开 Home 工作区菜单时重抓 workspace/follow baseline。
- v0.100.0：Home「添加工作区…」对话框 v1：手输宿主路径 → workspace/create → refresh baseline/选中；真机 F:/erp 幂等。
- v0.101.0：终端应用 ui-theme.terminalFontSize（13→16 真机 log/截图，再还原13）。
- v0.102.0：Markdown 内联/围栏代码应用 ui-theme.codeFontSize（delta）；新增 MarkdownTest，总单测30。
- v0.103.0：从 session/projections.modelSelection 恢复已选模型显示（DeepSeek-V4.1-Flash 截图）。
- v0.104.0：模型菜单当前项 CheckMark（截图 chat-v107）。
- v0.105.0：GoalBar 编辑/清除/恢复 v1：goal projection 解析 + goals/edit|clear|resume；真机 edit rev1→resume rev2 成功。
- v0.106.0：goals/clear 用临时目标真机验证 + 修清除后 GoalBar 残留（projection goalId null 时清 goalObjective）。
- 本轮发布 v0.107.0 / versionCode 108（上一版 v0.106.0 / code107），30 单测。

## 仍未完成（同 REQUIREMENTS-95 的未完成项）

1. host 无有效 API key → 成功回答/真实 text-delta/真实模型选择成功仍未验证。
2. 设置：语言、模型增删、Agent 预设切换、远程设备、快捷键、导入；「打开配置文件」仍占位。
3. 会话删除/置顶/归档、消息级 fork atSeq；「在应用中打开」仍占位。
4. workspace/follow 仅 baseline + 菜单打开刷新；无持续增量；添加工作区只手输路径；选择仍是本地持久化。
5. 文件无图片/二进制预览、watch/refresh、真实多标签；上传/附件 picker 缺失。
6. 终端非 xterm（无 DSR/光标/宽字符/完整键盘/多终端）；terminal/watch 未接。
7. 自动化/插件页、部分设置 tab 静态；动效/多尺寸/无障碍/UI 自动化未系统做完。
8. WS snapshot 初始化/断网重连真实演练未做。
9. goal busy/防连点、maxGoalRounds 编辑、phase 动态标签未做；clear 不可撤销。
