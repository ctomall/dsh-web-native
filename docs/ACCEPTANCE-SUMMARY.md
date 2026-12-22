# 验收总览（旧快照：第 412 轮 / v0.410.0 起）

> **已过期：最新接手事实请看 `STATUS-LATEST.md`（v0.480.0 / 121 单测 / ui-smoke16）。** 下文是历史快照，其中的单测数、发布版本、剩余缺口描述不应直接当作当前状态；目标仍未全部达成，goal active，8 pending。

## 结论

**目标未全部达成**，goal 仍保持 active。v0.260.0 修复打开即显示 SampleChat 假“任务已停止”/假目标/假统计的启动 bug，加 DSH 启动动画与自定义图标；57 单测、UI 冒烟 16 PASS行。主要聊天/会话/设置/文件/插件/终端/工具详情页面均有可运行实现，
并做了大量真机验收、冒烟自动化与发布；但下面「仍未完成」是真实功能或验收缺口，不能视为完成。

## 当前质量门 / 发布

- **57 条 JVM 单测**、`:app:assembleDebug`、`:app:lintDebug` 通过。
- 每轮一版本：SemVer minor +1，versionCode +1；GitHub Actions 自动签名 APK + update.json；app 内检查更新/下载/安装。
- 最近发布：v0.409.0 / code 410（run `50800843670`，sha256 `85e3bac3…`，size 11,886,774）；上一版 v0.408.0 / code 409。
  v0.260.0 修复启动显示 SampleChat 假停止/假目标/假统计：ChatUiState.startup、adoptSessionList、错误重试、默认模型 + DSH 启动动画/图标；
  **51 单测**；UI 冒烟 16 PASS 行（14 原有功能段 + 2 条启动负向断言）；FINAL-VERIFICATION 第153轮刷新；
  v0.266.0 QA-265 独立下载校验公开 v0.265.0 APK：size/SHA256/aapt2/apksigner 自洽（QA-265.md）。
  v0.269 重试实测恢复；v0.271 readOnly；v0.272 Registry；v0.273 终端键；v0.274 approvedBuilds；v0.276/0.277 TIFF 真机预览；v0.278 终端退格；57单测，安装v0.278后ui-smoke16 PASS行。
  v0.250 host 注入 pnpm；v0.252 本地 dshprobe bundle 真机 install applied/installed1→remove applied/installed0；
  v0.253 UI 冒烟适配 host 重启后的终端/cwd → 14 PASS；v0.256 安装对话框加 saveExact「保存精确版本」；
  v0.257 双选项极端组合小屏1.3dark 截图；v0.258 saveExact 后 UI 冒烟 14 PASS 回归。
  v0.245.0 刷新 FINAL-VERIFICATION：最终重跑 UI 冒烟 14 PASS（含 read-image-preview），emulator font1.0/1080x2400/420/night no，git v0.244.0 clean。
  复启：120 轮上限已解除 → maxGoalRounds 140；v0.230.0 加 installBundle API + 安装对话框（空校验/取消真机），
  v0.231.0 真实调用无效 spec 得到 host application=failed（缺 pnpm）后修正误当成功、dialog 显示 `安装失败（install / failed / exit 1）`；
  v0.233 对话框小屏1.3dark；v0.234 read_image schema；v0.235 实现 read_image 图片预览（session/attachment base64 → BitmapFactory
  → ToolImagePreview，真机 log bytes26437 decoded=true、read-image-preview.png）；v0.237 安装后启用选项（是→否→是）；v0.238
  removeBundle API+移除确认框（参考 host 无 removable，未真机验证）；v0.239 v0.238 APK QA-240；v0.240 带启用选项的对话框小屏1.3dark；
  v0.242 UI 冒烟摘要/复制改按 dump bounds（会话变长后旧坐标失效）；v0.243 UI 冒烟新增第14项 read-image-preview → **14 PASS**。
  仍无成功安装证据。v0.218-0.223 为小屏+1.3 布局修复/验收。
  v0.224.0 APK 独立校验通过（QA-228：SHA256 d5504637… / 11,760,522 bytes、证书 CN=DSH Web Native、aapt2 225/0.224.0）。
  发布产物独立校验（v0.204.0 APK）：SHA256 66e4a554… / 11,760,522 bytes 与 manifest 一致、apksigner 证书 CN=DSH Web Native、aapt2 包版本 205/0.204.0 — 见 `docs/QA-208.md`。
  注：第 204-209/211/212/215/217 为 docs-only；第 210 轮 Ctrl 失焦取消；v0.216-0.223 含小屏+1.3 settings tabs 宽、plugins header 高、automation filter 横滚、composer 发送键保留等修复。
- 发布 workflow 偶发 Maven Central 429 / GitHub 502：rerun 或重看后成功（429:180/189；502:216）。
- 48 单测、验收脚本、截图、视频、主进度：`docs/PROGRESS.md`、`docs/UI-SMOKE.md`、
  `docs/reference/android-screens/`、`docs/reference/android-videos/`。

## 已有并验证（概览）

- **Chat**：真实 session timeline / 历史分页 / Markdown / 流式文本 / GoalBar / StatsDock / Composer / 附件上传（含 inline image）/
  @ 文件与 session 提及、/ 指令、命令执行 / 模型与权限菜单 / 复制/导出/fork/反馈 / WS follow 重连 / 新会话 / 模式 / 工作区。
- **会话与工作区**：置顶/重命名/归档/工作区改名删除/排序/新建、本地恢复。
- **设置**：settings/describe 回填、外观/字号真实主题、API key 保存、Agent 预设默认、
  打开配置文件 JSON、模型列表读/加/删、deviceHub/list 真实设备。
- **文件预览**：多文件标签、文本分页、图片/HEIC/SVG、PDF 前 10 页、DOCX/PPTX/XLSX/ODF 文本；
  workspaceFiles/changes 自动刷新、搜索、路径导航；仍无 TIFF/xls。
- **插件**：239 inventory 清单 + setPluginEnabled 开关；29 bundles list + setBundleEnabled 开关；刷新；搜索过滤（session→匹配 21/包 5）。
- **终端**：terminalCreate/attach/close、start 页 terminal/list 继续已有终端、exitCode 筛选 chips、terminal/watch 刷新；
  键条 Esc/Tab/Ctrl+C/方向 + 多个固定 Ctrl 组合 + 粘滞 Ctrl（A–Z control code；Ctrl+Space 等非字母控制键）+ 5s 超时 + 输入框失焦取消
  （v0.213.0 Ctrl+Space 真机 log；v0.210.0 真机点收起右栏 log lost focus armed=false；点空白/隐藏 IME 不失焦）。
- **工具详情**：统一 dialog；两处 dialog 类型 badge（编辑/终端/图片/搜索/读取）+ diff 行高亮 helper；
  ToolDetailsDialog 参数 JSON 多行缩进、复制全部→已复制；真机验证 搜索/读取 badge、pretty 参数、复制。
- **动效证据**：关闭侧栏渐变 13 中间帧（128 轮）；5x animator_duration_scale 开启侧栏 37 中间帧 / 11 个亮度值
  （PTS 49→85 ≈0.954s；194 轮）；正常速度（animator scale 1）重录 33 帧/12.32fps，捕到 1 个中间帧
  255→196→126（v0.211.0 / MOTION-OPEN-NORMAL.md），但不足以量正常时长/easing。
- **验收**：系统深色 **34 屏**（`dark/01..34*.png`；含 1.3字号、小屏、小屏+1.3 极端组合 chat/sidebar/settings/plugins/automation/
  right-sidebar/files/terminal/dialog/keyboard，及 settings tabs/plugins header/automation filter 修复验证）；
  小屏 360×640dp / 1.3 / 小屏1.3 组合 10 页（此前轮）；`tools/ui-smoke.mjs` **14 PASS**（8 入口 + 两处 dialog/复制 + read_image 图片预览）。
- **错误态尝试**：airplane-mode / wifi disable 未切断 emulator→host 10.0.2.2，未得到 error UI（188 轮）。

## 仍未完成（timeline 8 个 pending）

1. `gap-settings`：快捷键编辑 / 导入 DeepSeek 会话 / 添加模型提供商 / 语言切换。v0.311 加只读「快捷键与输入操作」Dialog（聊天/终端/粘滞Ctrl/插件安装说明；真机截图shortcuts-dialog），自定义录键编辑未接入；仍缺快捷键编辑。v0.356「添加模型提供商」打开只读 settings/describe 配置文件 Dialog（真机截图provider-open-config-1080），不是新增提供商表单；仍缺添加提供商/语言。v0.368「导入 DeepSeek 会话」实现**上传 ZIP** 全流程（limits→workspace baseline→文件选择→流式POST NDJSON→progress/outcome→真机成功导入并显示 Imported probe 会话；截图deepseek-import-success/chat），v0.415.0 outcome.ok 后 listSessions+adoptSessionList 自动刷新会话列表（真机无重启侧栏出现 Imported auto-refresh probe，截图deepseek-import-autorefresh-1080），v0.416.0 上传字节进度（onUpload节流首块/约每MiB/末块，2单测总79；真机log上传11/11字节），v0.417.0 上传中可取消；v0.420.0 导入对话框显示LinearProgressIndicator进度条与上传一位小数%、Host n/K，结束后隐藏旧进度文本（真机384MiB截图deepseek-import-upload-progress-1080，dump9.1%）（取消导入按钮/返回键→job.cancel、invokeOnCompletion disconnect；真机384MB假ZIP取消→提示已取消、随后11B错误响应成功=Host槽位释放）；v0.431.0 接入账号导入客户端：limits.account时显示按钮→POST账号路由，NDJSON export/download/progress/outcome与进度/错误；参考Host无登录账号，真机点击得signed-out中文提示（log account import failed: signed-out），成功导出未验，仍无登录UI/账号卡片。host `shortcuts` 仅 stopSequenceMs、
   `locale` keys 空、`llm-pi-ai.providers` schema 复杂。
2. `gap-files`：xls；office 无格式/图片/表格结构。v0.291 ODS 单元格同行以「 | 」分隔、行间换行（真机 odsprobe.ods 两行验证，截图ods-preview-1080.png）；v0.313 支持 number-columns-repeated（上限64，真机 alpha |  |  | beta，截图ods-repeated-preview-1080.png）；v0.335 支持 number-columns-spanned/covered-cell（真机 merged |  | after，截图ods-merged-preview-1080.png）；v0.414 支持 number-rows-repeated（每表封顶200行，真机 repeat-once1/row-repeat3/cap-row196 且百万空行不膨胀，截图ods-row-repeat-1080.png）；v0.276 加基础 TIFF（未压缩8bit chunky RGB/灰度）解析+2单测，第167轮真机160×96成功（tiff-preview-1080.png）；v0.294 加 Deflate/PackBits/Predictor2（61单测）；第185轮真机160×96 Deflate TIFF预览成功（tiff-deflate-preview-1080.png）；v0.325 加 LZW(compression5)并真机160×96 LZW TIFF预览成功（tiff-lzw-preview-1080.png）+fixture单测（66单测）；PackBits仍仅单测；v0.343 加 orientation tag1..8（真机orientation6 160×96→96×160+截图）；v0.418 修 photometric0 WhiteIsZero灰度反相（255-sample，新增1单测）；v0.419 加 photometric3 palette ColorMap索引映射（新增1单测）；v0.424 加 ExtraSamples=1关联alpha去预乘/直通alpha；v0.427 加 16-bit samples1 灰度高8位展开；v0.428 加16-bit predictor2重建；v0.429 加16-bit RGB/RGBA与按通道预测；v0.430 加tiled TIFF（322-325，边缘裁剪，新增1单测总90）；CMYK/JPEG/多页仍不支持。
3. `gap-terminal`：v0.273 新增 Home/End/PgUp/PgDn/Ins/Del/Shift+Tab、Ctrl+方向、F1–F12、Ctrl+Space keybar（xterm 序列单测+真机 Home 发送 seq3）；v0.278 加退格删除；v0.315 加 \r 回车；v0.317 加 CSI K/G/C/D；v0.320 加 CSI J 清屏；v0.322 改行列缓冲并支持 CSI A/B/E/F/H；v0.330 加 X/P/@编辑+s/u+d行定位（67单测）；v0.333 加 alternate screen；v0.338 加 CSI r滚动区域+LF区域滚动（69单测）；v0.340 加 CSI S/T滚屏、L/M插删行（70单测）；v0.413 加常见BMP双宽/全角字符占两列（占位续格+孤立半格修复+宽字回退，4单测→75总单测）；v0.421 加UTF-16代理对emoji占两列/半格修复；v0.425 加按Host cols自动换行/CSI?7h-l开关；v0.426 加水平Tab 8列制表位/按列宽截断（新增1单测总85）；仍缺组合/零宽字宽、完整VT与真机ANSI核对
   （Ctrl 粘滞+5s超时+失焦取消已做）。
4. `gap-motion` / `accept-motion`：菜单 fade、tab、dialog、滚动等其它动效；正常时长/easing 未比对（5x 只是定性）。
5. `gap-tools`：每类型独立卡；终端/搜索专用视图；diff 高亮仅 helper 单测、复制未回读剪贴板。read_image 图像预览 v0.235.0 已做（单图会话真机）。
6. `accept-screens`：错误态未触发；其它页小屏 1.3+dark、无障碍、UI 自动化只覆盖文本 contains（不覆盖像素/动效）。
7. `gap-plugins`：v0.230 installBundle API + 对话框；v0.231 失败判定；v0.237 启用选项；v0.238 removeBundle 确认框；v0.250 pnpm 探查+60s timeout；**v0.252.0 本地 dshprobe bundle（含 dsh.bundle.patch）真机成功安装（applied/changed true/installed1）→移除确认→removeBundle applied→installed0**。v0.256.0 加 saveExact「保存精确版本」选项（UI切换真机，未验安装持久化）。v0.271.0 解析 pluginInventory entry 的 readOnlyReason 并显示「只读/锁」禁用开关（参考 host readOnly=0，未真机触发只读项）。v0.272.0 加 Registry 可选输入（空则省略，UI/极端布局验证；未用非空值实装）。仍缺：requestId 进度/取消、approvedBuilds UI、本地文件选择器；只读原因文案/受限条目实测；请求取消/下载大包未验。

## 交付建议（下一接手）

- 先把 README / HANDOFF-2026-12-20.md / PROGRESS 末尾读一遍；清单以 timeline pending + 本文件为准。
- 先补大缺口再做 rounding：settings 需查 host API；plugins install 需要 installBundle/waitForInstall 流；
  terminal 宽字符已加BMP双宽占两列/编辑修复（仅单测；emoji/组合字宽/完整terminal emulator仍缺）；无障碍需 review semantics/contentDescription。
- 勿把 goal 标 complete；每条新改动保持：单测/lint → 新 docs → PROGRESS/CHANGELOG/README → bump → tag → workflow watch →
  latest manifest 核对 → release docs commit → timeline → 中文总结。
- 第 120 轮自动轮上限收口快照见 `docs/CLOSEOUT-120.md`（目标未全达，goal 保持 active）。
- 第 140 轮（解除 120 上限后第二轮上限）收口见 `docs/CLOSEOUT-140.md`：目标仍未全部达成，8 pending 保持，**未标 complete**。
