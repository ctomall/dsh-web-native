# adb/uiautomator UI 冒烟自动化（v0.188.0 初版 / v0.189.0 6 屏 / v0.190.0 8 入口 / v0.192.0 轨迹 dialog / v0.194.0 对话摘要 dialog+复制，13 PASS，第 191-193、195-197 轮）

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
  4. 重启 → 左栏 → 点 插件 (150,360) → 等 1500ms → 断言 plugins: 原文 contains `本机插件`、`插件包`、`已启用`。
  5. 重启 → 左栏 → 最底 更多 (145,2332) → 等 500ms → 断言 more-menu: `text="设置"`；点设置 (110,2000) → 等 900ms →
     断言 settings: `text="设置"`、`text="通用设置"`、`text="模型"`、`text="Agent 预设"`、`text="语言"`。
  6. 重启 → 左栏 → 自动化任务 (200,450) → 等 1000ms → 断言 automation: `text="自动化任务"`、`text="新建"`、`text="已开启"`、`text="已暂停"`。
  7. 重启 → 右栏 (1011,66) → tap 工作区文件 (500,930) → 等 1300ms → 断言 files: `text="文件"`、`text="__pycache__"`、`搜索文件`。
  8. 重启 → 右栏 (1011,66) → tap running e432167d 卡 (500,1660) → 等 1400ms → 断言 terminal: `text="终端"`、
     `Microsoft Windows`、`Ctrl+C`、`关闭终端标签`。
  9. 重启 → 点 轨迹 tab (230,160) → 等 800ms → 点工具调用行 (60,685) → 等 700ms → 断言 trajectory-tool-detail:
     `工具调用详情`、`读取`、`复制`、`关闭`（打开的是 TrajectoryDetailDialog）。
 10. 重启 → 等 4s → 断言 chat-process-summary: `已搜索代码`、`2 项 ›` → tap (500,1560) → 等 700ms →
     断言 tool-details-dialog: `工具调用详情`、`2 项`、`搜索`、`读取`、`复制`、`关闭` → tap (755,660) → 等 300ms →
     断言 tool-details-copied: `已复制`。
 11. 重启 → 等 3s 把 app 留在新 chat；最后打印 `UI-SMOKE PASSED` / `UI-SMOKE FAILED`（exit code）。
- 不改 host 设置、不改插件开关、不改字体/主题；只是冷启 + 导航 + dump。

## 本次运行（emulator-5556，light/font1.0）

```
device=emulator-5556 adb=E:\dev\android-sdk\platform-tools\adb.exe
PASS chat: "text=\"对话\"", "text=\"轨迹\"", "text=\"OK\""
PASS left-sidebar: "text=\"插件\"", "text=\"自动化任务\"", "text=\"新会话\"", "text=\"工作区\""
PASS right-sidebar-start: "text=\"工作区文件\"", "text=\"新建终端\"", "text=\"更多工具\""
PASS plugins: "本机插件", "插件包", "已启用"
PASS more-menu: "text=\"设置\""
PASS settings: "text=\"设置\"", "text=\"通用设置\"", "text=\"模型\"", "text=\"Agent 预设\"", "text=\"语言\""
PASS automation: "text=\"自动化任务\"", "text=\"新建\"", "text=\"已开启\"", "text=\"已暂停\""
PASS files: "text=\"文件\"", "text=\"__pycache__\"", "搜索文件"
PASS terminal: "text=\"终端\"", "Microsoft Windows", "Ctrl+C", "关闭终端标签"
PASS trajectory-tool-detail: "工具调用详情", "读取", "复制", "关闭"
PASS chat-process-summary: "已搜索代码", "2 项 ›"
PASS tool-details-dialog: "工具调用详情", "2 项", "搜索", "读取", "复制", "关闭"
PASS tool-details-copied: "已复制"
UI-SMOKE PASSED
exit=0
```

## 未做 / 限制

- 覆盖 8 个入口的静态文本存在性（chat、左栏、右栏开始页、plugins、more-menu→settings、automation、files、terminal）
  + 轨迹工具详情 dialog（`轨迹` tab → 工具调用行）+ 对话摘要 ToolDetailsDialog/复制→已复制，共 13 个 PASS 标签；
  不覆盖视觉像素/颜色/动效、键盘、错误态、无障碍。
- 断言是字符串 contains，不校验节点可点击/层级/语义；文案改变会假失败，需同步脚本。
- 依赖 uiautomator 的 XML 文本（多行参数/无 text 的组件不可见）；未接入 Gradle/CI，仅本地手动执行。
- 跑过 5 轮（round 191 3 屏 PASS、round 192 扩 6 屏、round 193 扩 8 入口 9 PASS、round 195 加轨迹 dialog 10 PASS、round 197 加对话摘要 dialog/复制 13 PASS），未做连续重复/失败注入测试。
- files 断言依赖 `__pycache__` 目录存在；terminal 断言依赖 running e432167d 卡在 (500,1660) 以及「Microsoft Windows」正文；
  trajectory-tool-detail 依赖 轨迹 tab 的首批 tool/call 行在 (60,685) 且 badge 为「读取」；
  chat-process-summary 依赖重启后滚动底部位置、摘要 `已搜索代码`/`2 项 ›` 在 (500,1560)，tool-details 的 复制按钮依赖坐标 (755,660)；
  换会话/关闭终端/改文案需要更新脚本坐标或标签。

## 第 245 轮加固（v0.242.0）：滚动变长后摘要/复制按钮改按 bounds 点

- 第 133/140 轮：我们在参考会话加了一轮 `read image home`（触发 read_image 的真实图片结果）后，旧 UI 冒烟第 10 段失败：
  `FAIL tool-details-dialog missing 工具调用详情,关闭`、`FAIL tool-details-copied missing 已复制`。
  原因：旧坐标 tap(500,1560) 是按之前对话滚动位置选的；对话变长后 1560 落在旧「已完成」行附近，没有打开 dialog。
- `tools/ui-smoke.mjs` 加 `boundsOfText(xml,text)` helper（转义文本后从 uiautomator node 的 bounds 计算中心点）。
  第 10 段改为：`chatXml=dump()` → 找 `2 项 ›` 中心并 tap → dump dialog → 找 `复制` 中心并 tap → 验证 `已复制`。
  其它步骤（设置/文件/终端等固定坐标）本轮未改。
- 重跑 `node tools\ui-smoke.mjs`（emulator-5556，1080x2400/420/font1.0/light）→ **13 PASS / UI-SMOKE PASSED exit0**。
- 限制：只解决对话摘要/复制这两处随会话长度漂移的点击；其它固定坐标仍依赖当前 fixture；不覆盖像素/动效/错误态/无障碍。

## 第 246 轮扩展（v0.243.0）：新增第 14 项 `read-image-preview`

- 背景：v0.235.0 加了 read_image 图片预览；本轮把「dialog 含真实附件图」也纳入 UI 冒烟回归。
- `tools/ui-smoke.mjs` 第 11 段：在 `tool-details-copied` 后 `restart()` → 等 4s → dump 找 `4 项 ›` 的 bounds 中心并 tap →
  等 3s 图片加载 → 在 dialog 内 swipe 两次（500,1450→500,600，再 →500,700）滚到第 4 项 read_image →
  `check('read-image-preview', dump(), ['read_image','工具图片','结果'])`。
- 首次加时失败（`missing read_image, 工具图片`）：因为 dialog 初次打开只显示前 3 项，read_image 卡与图片在滚动区下方；
  加入两次滚动后通过。另首次 bounds 点击没设 scroll 也失败，已修。
- 重跑 `node tools\ui-smoke.mjs` → **14 PASS / UI-SMOKE PASSED exit0**（13 旧 + 1 read-image-preview）。
- 第 11 段依赖当前 OK 测试会话已有一轮 read_image（`4 项 ›` 摘要）；若换会话/清历史需重新触发或跳过该段。图片加载等待为固定
  3s；未断言像素内容，只断言 dump 中的 `工具图片`（Image contentDescription）、`read_image` 和 `结果` 文本。

## 第 256 轮加固（v0.253.0）：参考 host 重启后终端 fixture 丢失 + cwd

- 第 143 轮为插件实验重启过隔离 host 53999：先前 running e432 终端不再存在，旧冒烟步骤 8 的固定 tap(500,1660) 失败
  （`FAIL terminal missing text="终端", Microsoft Windows, Ctrl+C, 关闭终端标签`）。
- `tools/ui-smoke.mjs` 步骤 8 改为：右栏 dump 找 `cmd.exe` 的 bounds 中心 → tap 已有终端；若没有，则找 `新建终端` 中心 → tap
  （app 会创建并 attach 新 cmd.exe 终端）→ 等待；断言改为 `['Microsoft Windows','Ctrl+C','关闭终端标签']`（新终端 tab 文本是
  `cmd.exe` 而非旧的 `终端`，故不再断言「终端」）。
- 重启后再次冒烟又发现 `FAIL files missing "__pycache__"`：因为我们的 host wrapper 用会话 cwd `F:\dsh-app` 启动，workspaceFiles
  变成 F 盘而不是默认 `default-workspace`。修正 `refhost-start-with-pnpm.ps1` 加 `Set-Location default-workspace` 并重起。
- 最终重跑 `node tools\ui-smoke.mjs` → **14 PASS / UI-SMOKE PASSED exit0**（files 回到 __pycache__，terminal 用新创建的 cmd.exe）。
- 注意：此后参考 host 53999 由 wrapper 任务运行（pnpm PATH + cwd default-workspace）；终端 e432 不再存在，改由新 cmd.exe 终端顶替。

## 第 265 轮（v0.262.0）：启动假数据负向回归 + waitForDump

- `tools/ui-smoke.mjs` 新增 `checkAbsent`：冷启动 chat 步骤追加两条负向断言：
  - `chat-no-sample-stop` 不得包含 `任务已停止` / `第一版范围` / `待继续的目标` / `2 轮 64 步` / `7.6M tok`；
  - `chat-model-selected` 不得包含 `请选择模型`（真实 catalog 加载后自动选 DeepSeek-V4.1-Flash）。
- 新增 `waitForDump(needle,timeoutMs)`：chat 启动等 `text="OK"` 最多 8s；plugins 页 tap 后等 `插件包` 最多 10s（此前固定1500ms
  偶发缺页面导致一次 FAIL，手动等一会儿能正常显示，属启动后加载抖动）。
- 重跑 node tools/ui-smoke.mjs → 输出 **16 个 PASS 行**（14 个原有功能段 + 2 条新增启动负向断言），
  `UI-SMOKE PASSED` / exit0；`node --check` 通过。本轮未改 app，51 单测保持。

## 第 275 轮（v0.272.0）trajectory 等待加固

- 一轮验证中 `trajectory-tool-detail` 偶发 missing（前一步 chat 正常），重跑即 16 PASS；为避免 app 刚启动完成时过早点击：
  step9 在 restart+sleep5500 后再 `waitForDump('text="OK"',8000)`，trajectory tab 点击后 sleep 800→1000，
  tool dialog 用 `waitForDump('工具调用详情',6000)` 代替固定 sleep700。
- 重跑 `node --check` + `node tools\ui-smoke.mjs` → `UI-SMOKE PASSED` / exit0，trajectory/摘要/图片预览均通过。
- 同轮 app：安装对话框新增可选 Registry 输入（v0.272.0），见 `PLUGIN-INSTALL-DIALOG.md`；正常与极端布局修复/截图已记录。
