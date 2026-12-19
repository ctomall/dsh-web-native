# Handoff — DSH Web Native（第 94 轮 / v0.94.0）

## 当前基线与位置

- 仓库（公开）：https://github.com/ctomall/dsh-web-native
- 工程：`<workspace>/dsh-web-android`
- 最新发布目标：v0.94.0 / versionCode 95（本文件随该 tag 发布）；上一发布 v0.93.0 / code 94。
- 一步一版本流程：改码 → `gradlew :app:testDebugUnitTest :app:assembleDebug` → CHANGELOG/PROGRESS/README → `node tools/bump-version.mjs minor` → commit/push main → tag → push tag → `gh run watch` → 核对 `releases/latest/download/update.json` → PROGRESS 记 run id/size → commit/push → timeline done/pull。
- 近期 Maven Central 偶发 HTTP 429 构建失败：`gh run rerun <id> --failed` 一次通常成功；统计时说明 rerun。

## 环境

- Windows PowerShell；Android SDK `E:\dev\android-sdk`；模拟器 `emulator-5554`（390×844dp，1170×2532）。
- 项目 debug 包名 `dev.dsh.webnative.debug`；`adb install -r app/build/outputs/apk/debug/app-debug.apk`，`am start -W -n dev.dsh.webnative.debug/dev.dsh.webnative.MainActivity`。
- 参考 host：http://127.0.0.1:53999（隔离 DSH_HOME）；`adb reverse tcp:53999 tcp:53999`。参考 host 无 API key；prompt accepted 后会报 no API key。
- 参考 CDP 9333；`.tmp/dsh-web-ref/tools/cdp.mjs`/`eval-ref.mjs` 等。`.tmp` 在 workspace 根，不在 repo。
- 不修改 DSH 安装/`dsh-mobile-src`；不提交任何 cookie/token。

## 已验证主要能力

- Chat：真实 session/list→projections→page 时间线、Markdown、错误/目标/统计、Composer 发送/Stop、权限/模型菜单、更多操作复制 Markdown/Session ID、Session 日志 JSON 导出、fork、反馈、复制消息 Toast。
- 实时：session/follow WS events、assistant-stream text-delta 临时气泡、turn state、指数退避（仅单测覆盖）。
- 历史：初始最多20页、手动「加载更早的消息」、加载后不自动跳底。
- Home：新会话发送（sessionCreate+prompt）、模式→agentPreset、真实 workspace/follow baseline、工作区选择→cwd、selected session/mode/workspace 本地恢复。
- 设置：settings/describe 回填、通用选项/开关写回、ui-theme 真实明暗、fontSize 缩放 Chat、credentials API key 保存/移除、模型 catalog fallback（无路由 Toast）。
- 右栏：文件列表/搜索/文本预览分页、终端 terminalCreate/attach、IME 发送、idle snapshot、terminal/close、新建标签页回 start。
- 主题浅色截图走查（设置、Chat、侧栏、右栏、轨迹详情、插件、自动化、文件、终端）。
- 28 条 JVM 单测；许多真机 logcat/uiautomator/截图证据在 docs/reference/android-screens/、docs/PROGRESS.md 各轮。
- 发布：公开 APK + update.json + sha256 已下载验证（docs/QA-92.md）。

## 仍未做 / 下一步优先

1. host 没有有效 DeepSeek API key → 成功回答 / 真实 text-delta / 成功 session/selectModel 无法真机验证。可先用有效 key 重测模型目录、成功流和文本气泡。
2. 设置静态项（语言、模型增删/provider advanced、Agent 预设实际切换、远程设备、快捷键、导入）；「打开配置文件」仍 no-op（openSettingsDocument 探针会挂起，勿直接接）。
3. 会话删除/置顶/归档/消息级 fork atSeq；「在应用中打开」仍 no-op。
4. workspace/follow 只取首 baseline；未持续 receive replace/rename/delete/pin/archive；「添加工作区」no-op。
5. 文件：图片/二进制预览、watch/refresh、真实多标签；终端非 xterm（无 DSR/宽字符/键盘映射/多终端/terminal watch）。
6. Home：＋ 只插入 @（无 mention/附件 picker）；模型 fallback 在无路由时不可选。
7. 自动化/插件页多数静态；完整动效/多尺寸/无障碍/Compose UI 自动化未系统做。
8. WS snapshot 初始化/重放/真实断网重连演练未做。

## 快速回归

```powershell
cd dsh-web-android
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
$adb="$env:ANDROID_HOME\platform-tools\adb.exe"
& $adb install -r app\build\outputs\apk\debug\app-debug.apk
& $adb logcat -c; & $adb shell am force-stop dev.dsh.webnative.debug
& $adb shell am start -W -n dev.dsh.webnative.debug/dev.dsh.webnative.MainActivity
# 5s 后: adb logcat -d -s DshBackend DshWorkspace DshRealtime DshTheme DshTerminal
```

- 注意 `adb logcat -d -s Tag` 输出是字符串，PowerShell 里 `Select-String` 再用 `$_ .Line`；直接 ForEach 字符串会有 `.Line=null`。
- 启动预期（参考 host 可用时）：`session/list ok`、`session/projections ok`、`session/page ok … pages=2 records=666 mapped=20`（on a large session）、`DshWorkspace baseline ok: 8 workspaces`、`ws open for session-…`、`DshTheme chat font size=14`。
