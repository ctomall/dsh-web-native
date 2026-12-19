# 第 99 轮最终状态快照

- 工程：`dsh-web-android`，Kotlin + Jetpack Compose，原生 Android，不是 WebView。
- 最新已发布：**v0.97.0 / versionCode 98**，公开 latest update.json size 11,465,318，asset `dsh-web-native-v0.97.0.apk`；v0.97.0 release workflow success。
- 测试：**29 条 JVM 单测**全过，`assembleDebug` 成功；v0.98/99 轮是自检/状态文档，无新代码版本。
- 关键真机证据：docs/PROGRESS.md 按轮记录版本、run id、未做；docs/reference/android-screens/ 截图；v0.65-smoke.mp4；QA-92 下载比对 APK size/sha。
- 最近代码增量：v0.97.0 切换会话时清 selectedModel 显示 + 单测 29。

## 已实现（摘要）

独立工程与发布链（一步一版本、GitHub Actions、update.json、in-app 一键升级）；Chat 真实时间线/分页/加载更早、Markdown/错误/目标/统计、Composer/发送/Stop/复制、更多菜单（复制、导出 JSON、fork、反馈）、WS session/follow + 退避；Home 新会话发送、模式→agentPreset、真实 workspace baseline + cwd、本地恢复 session/mode/workspace；设置 settings describe/update、明暗主题、fontSize、API key credentials、模型 fallback；右侧文件列表/搜索/文本预览、终端 create/attach/IME/idle/close；轨迹详情、浅色多屏走查。

## 未完成（整体目标未达成；goal active）

- host 无 DeepSeek key：成功回答/text-delta/成功模型选择未真机验证。
- 设置静态动作（语言、模型增删/provider advanced、Agent 预设切换、远程设备、快捷键、导入；打开配置文件 no-op）。
- 会话删除/置顶/归档/消息级 fork atSeq；更多菜单「在应用中打开」no-op。
- workspace/follow 只读首 baseline，未 follow 增量/重连；添加工作区 no-op；选择本地 title 持久化。
- 文件图片/二进制预览、watch/refresh、真实多标签；终端非 xterm（DSR/宽字符/完整键盘/多终端）；Home mention/附件 picker 缺失。
- 自动化/插件页、不少设置 tab 仍多为静态视觉；动效/多尺寸/无障碍/Compose UI 自动化未系统做完；WS snapshot 初始化/真实断网重连未验。
- 因此不调用 update_goal complete；若继续，优先提供有效 API key 做真实模型/流回归，再补上述高价值缺口。

## 证据入口

- docs/REQUIREMENTS-95.md：原目标逐条对照（部分达成）。
- docs/STATUS-90.md：v0.81–v0.89 新增与缺口。
- docs/QA-92.md：公开 APK 哈希/大小自洽。
- docs/HANDOFF-94.md：环境、发布流程、快速回归。
- docs/PROGRESS.md：逐轮进度与限制。
