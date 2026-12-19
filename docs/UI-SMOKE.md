# adb/uiautomator UI 冒烟自动化（v0.188.0，第 191 轮）

## 前因

accept-screens 仍缺「UI 自动化」。前几轮验收都靠手动 adb tap + dump + node helper。本轮加了一个可重复执行的脚本
`tools/ui-smoke.mjs`，把 3 个固定入口的 UI 断言跑成 PASS/FAIL（不依赖人工看截图）。

## 脚本（tools/ui-smoke.mjs）

- 运行：`node tools\ui-smoke.mjs`（默认 serial `emulator-5556`；可传第二参数）。
- adb 路径：`ANDROID_HOME\platform-tools\adb.exe`（无 ANDROID_HOME 时用 PATH 的 adb）。
- 逻辑：`adb -s <serial> shell uiautomator dump /sdcard/dsh-ui-smoke.xml` → `adb exec-out cat` 读 XML；
  `check(label, xml, needles)` 断言 `xml.includes('text="…"')`，缺一个就 `console.error FAIL ...` 并 `process.exitCode=1`。
- 步骤与断言：
  1. `am force-stop` → `am start -W -n dev.dsh.webnative.debug/dev.dsh.webnative.MainActivity` → 等 4s → 断言
     chat: `text="对话"`、`text="轨迹"`、`text="OK"`。
  2. tap (69,66) → 等 650ms → 断言 left-sidebar: `text="插件"`、`text="自动化任务"`、`text="新会话"`、`text="工作区"`。
  3. 重启 → 等 4s → tap (1011,66) → 等 1200ms → 断言 right-sidebar-start: `text="工作区文件"`、`text="新建终端"`、`text="更多工具"`。
  4. 重启 → 等 3s 把 app 留在新 chat；最后打印 `UI-SMOKE PASSED` / `UI-SMOKE FAILED`（exit code）。
- 不改 host 设置、不改插件开关、不改字体/主题；只是冷启 + 导航 + dump。

## 本次运行（emulator-5556，light/font1.0）

```
device=emulator-5556 adb=E:\dev\android-sdk\platform-tools\adb.exe
PASS chat: "text=\"对话\"", "text=\"轨迹\"", "text=\"OK\""
PASS left-sidebar: "text=\"插件\"", "text=\"自动化任务\"", "text=\"新会话\"", "text=\"工作区\""
PASS right-sidebar-start: "text=\"工作区文件\"", "text=\"新建终端\"", "text=\"更多工具\""
UI-SMOKE PASSED
exit=0
```

## 未做 / 限制

- 只覆盖 3 屏的静态文本存在性（chat、左栏、右栏开始页）；不覆盖视觉像素、颜色、动效、点击跳转后的更多页
  （plugins/settings/automation/terminal/dialog/file list 等）、键盘、错误态、无障碍。
- 断言是字符串 contains，不校验节点可点击/层级/语义；文案改变会假失败，需同步脚本。
- 依赖 uiautomator 的 XML 文本（多行参数/无 text 的组件不可见）；未接入 Gradle/CI，仅本地手动执行。
- 仅跑过一轮（一次 PASS），未做连续重复/失败注入测试。
