# 文件预览「复制文本」动作（v0.542.0，第 431/544 轮）

- 之前右侧文件预览只能看/滚动，长文本无法一键复制。本轮在 `WorkspaceFilePreview` 顶栏（返回文件列表与文件名之间）新增「复制文本」按钮：
  - 显示条件：`!loading && error == null && loadedText.isNotEmpty()`（文本/Office 提取文本均可用；图片/PDF 等 loadedText 为空时不显示；`.xls` 二进制回退提示有文本时会一起显示，可复制提示）；
  - 点击：`previewContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager`，`setPrimaryClip(ClipData.newPlainText("dsh-file-preview", loadedText))`，并 `Toast "已复制文件文本"`；
  - Compose `clickable(role = Role.Button)`；新增 imports ClipData/ClipboardManager/Context/Toast/Role；不改变加载/滚动/更多加载。
- 真机：Host workspace 临时文件 `copypreviewprobe.txt`（两行 `COPY PREVIEW ALPHA` / `第二行 content`）；安装 build→右侧边栏文件搜索→打开预览，uiautomator 有 `text="复制文本"` 按钮 `[554,26][683,74]` 与文本。截图 `docs/reference/android-screens/file-preview-copy-text-1080.png`。
- 剪贴板实证：点按钮（618,50）后 force-stop/重启 app→右侧边栏终端→点输入框→`adb shell input keyevent 279`（PASTE）→uiautomator 的 EditText text 为 `COPY PREVIEW ALPHA\n第二行 content`（两行换行保留，非仅 toast）。未向终端提交该文本。
- 清理 Host probe（exists_after=False）并重启；`node tools\\ui-smoke.mjs`→**16 PASS行/exit0**；134 单测、assembleDebug/lintDebug通过。
- 限制：仅复制已加载的 `loadedText`（文本预览分页时仅当前已取页，未自动请求全部）；Office 复制的是应用提取文本（含标题/说明/超链接等），非原始格式；不复制图片/PDF位图；不逐条选择；Toast 未在 uiautomator 捕获； clipboard 新行直接保留，粘贴到单行字段的行为由目标输入框处理。

## v0.558.0 第 447 轮：未加载完的文本预览把复制按钮标为「复制已加载」

- `WorkspaceFilePreview` 顶栏按钮与 Toast 反映分页状态：
  - `eof == true`：按钮 `复制文本`，Toast `已复制文件文本`（不变）；
  - `eof == false`（大文本只加载首页）：按钮 `复制已加载`，Toast `已复制已加载文本（还有更多未加载）`；点击仍复制当前 loadedText，不偷偷只标全量。
- 真机：Host 临时 `bigcopypreviewprobe.txt` 250行 `LINE-001 content`…；重启打开预览后首屏只取200行，uiautomator 顶栏按钮文本为 `复制已加载`（bounds 属于文件预览顶栏），正文显示 LINE-001…部分；截图 `docs/reference/android-screens/file-preview-copy-partial-1080.png`。未在此用例重复粘贴 200 行剪贴板内容；复制用同一 onClick/loadedText（小的 probe 已在 v0.542 验证过实际剪贴板两行）。
- 清理 probe（exists_after=False）、重启；`node tools\\ui-smoke.mjs` 本轮出现多次断言时序失败（先 read-image-preview、随后 left/right 等），force-stop/等 SystemUI20s 恢复后最终 **16 PASS行/exit0**（说明当前测试机在高频重启后易时序抖动，仅最终通过记录）；140 单测、assembleDebug/lintDebug通过。
- 限制：只是文案透明化，不自动加载全部/不追加复制剩余页；Office/图片仍是 eof true 语义；Toast 仍只按 eof 判断。
