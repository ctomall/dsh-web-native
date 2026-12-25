# 最新接手快照（v0.680.0 / 第 569 进度轮 / 2026-12-25）

> 最短当前事实入口。旧 `ACCEPTANCE-SUMMARY.md` / CLOSEOUT-* 的数字多为历史快照，勿当现状。**目标未全部达成，goal 保持 active，timeline 8 个 gap 叶子未完成；不要 complete。**

## 当前版本 / 质量门

- 最新已发布：**v0.680.0 / versionCode 681**（workflow `51754680474` 成功，sha256 `98d374119bf060eb563c687b61650308e3705f12c502f08dfb2ddb1991b68f3c`，size 11985078；latest update.json 确认为 0.680.0；相对 v0.679 为真机XLSX locale bracket货币验证截图；ui-smoke待Host旧会话404恢复后复跑）。
- JVM 单测 **175**；`:app:testDebugUnitTest :app:assembleDebug :app:lintDebug` 通过。`node tools\\clickable-roles-audit.mjs` → `ROLE-AUDIT total=185 withRole=177 intentional=8 PASSED`。
- `node tools\ui-smoke.mjs`：**22 PASS 行 / exit0**（v0.658 新增 Aa/.* 开关开/关及恢复4项，terminal-search-open/closed为v0.651）。脚本现在 `restartReady()` 等 OK（20s）+二次稳定OK+sleep1500ms；restart() force-stop后等500ms；v0.560 记录该击稳版连续两次16 PASS/exit0（不重启SystemUI）；automation 用 waitForDumpAll+缺「新建」重 tap 一次；chat-process-summary 等待可见摘要并动态读 N 项；不假定 2 项摘要永远可见。失败时先看当前 dump/滚动位置。
- Emulator `emulator-5556`，debug 包 `dev.dsh.webnative.debug`，`adb reverse tcp:53999 tcp:53999`；参考 Host `http://127.0.0.1:53999`，隔离 DSH_HOME `C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace\.tmp\dsh-ref-home`。当前参考 Host `permission.defaultPreset` = `workspace-write`；OK 会话当前 Host projection 权限 = `workspace-write`。模拟器曾在 v0.531 轮 UiAutomation timeout，重启并临时 disable 一批非必要 Google 背景包后恢复；若再 Timeout 可先等系统稳定/重启 SystemUI；v0.532 ui-smoke 已加3次 `dump()` 重试，首错自动 force-stop SystemUI+等12s（DSH_SMOKE_NO_UIAUTO_HEAL=1可禁）。
- 工程 `C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace\dsh-web-android`，main。timeline `tree-23fda552dba66d60`；goal `goal-6616c633-f33d-46c6-9282-cd02a78449bc` active/armed。

## v0.480–v0.629 关键新增（详见 README 文档索引 / PROGRESS；总检查点 CHECKPOINT-500）

- 权限/安全：默认权限可编辑（v0.476）；Full access 风险确认 Dialog 勾选才启用（v0.480），确认框 checkbox/button 无障碍语义（v0.497）；聊天权限菜单本地乐观→Host `commands/execute /permission <preset>`→失败回滚→成功后 `sessionProjections` 对账（v0.482/v0.490），后改为复用既有 `commandsExecute`（v0.501）；Full access 确认后真机 Host projection danger-full-access，再恢复 workspace-write（v0.485）；权限/模型/工作区/模式菜单 RadioButton 语义（v0.502–504）；设置外观三选 RadioButton+checked、设置下拉 Role.DropdownList + 下拉项 selected→checked、设置 Tab selected、聊天页对话/轨迹 Tab selected（v0.508–520 真机）。
- Host 命令时间线：`command/run` 显示「正在执行…」pending，`command/done` 原地替换「已执行 … · text」或 Error（v0.484/v0.491）；OK 历史已有多次 permission 命令，底部可见摘要从 2 项变为 4 项。
- XLSX：分数格式（v0.483 内置12/13）；单元格批注按sheet归属（v0.494/v0.509）；1904 日期系统（v0.495）；累计时长 `[h]/[m]/[s]`（v0.496）；AM/PM 12 小时制（v0.498）；内置英文缩写月名（v0.517）、m/d/yy 与 m/d/yy h:mm slash 日期（v0.541）、简单 ymd+/.- 日期与日期+时间格式的通用翻译（v0.547/v0.548）、颜色/区域标记+完整月名/周几（v0.555）、双引号日期字面量（v0.556）、反斜杠/填充占位与引号内时间字母忽略（v0.557）、时间字面量/中文时分秒/12-24小时（v0.561）；sharedStrings rPh 注音跳过（v0.499）、inlineStr rPh 跳过（v0.500）；外部超链接目标区（v0.505）+ display 标签（v0.507）+ 内部 location（v0.512）+ 隐藏 sheet 标记（v0.513）、drawing 内 pic/cNvPr 图片替代文字（v0.543）。此前 col对齐/bool/日期时间/数字格式/负数会计/文本第4分区/科学计数/真实表名顺序/空行标记仍在。
- DOCX：批注作者+文本（v0.486），批注正文 `[批注id]` 锚点（v0.489）；脚注/尾注文本（v0.487）与正文 `[id]` 引用（v0.488）；页眉/页脚文本（v0.493）；主文档超链接外链/锚点目标区（v0.514）；主文档图片 wp:docPr descr/title 图片说明区（v0.533）。
- PPTX：顶层表格行、演讲者备注、演示顺序、隐藏页标记、文本run超链接目标（v0.516）、p:pic 图片替代文字（v0.534）。ODS：时间回退、真实工作表名（v0.518）、隐藏表标记（v0.521）、text:a 超链接目标（v0.522）、draw:frame 图片替代文字（v0.540）；ODT/ODP 文本超链接目标（v0.525）、draw:frame 图片替代文字（v0.535）；无 text:p 时 boolean TRUE/FALSE + percentage 25.5%（v0.530）。TIFF：planar 条带/tiled+每平面 Predictor2。
- 终端：v0.523 修 CSI C/G/H/f 宽度约束/空格填充（128单测）。设置/聊天/对话框无障碍：Role.RadioButton/Switch/Tab/Checkbox、整行开关、设置下拉 selected（v0.497–524）；仅部分真机 dump，不等于完整无障碍。
- 文件预览体验：顶栏「复制文本」Role.Button（v0.542，真机 PASTE 读回两行）；文件预览/文件列表/搜索错误友好中文文案（v0.545–552），并扩展401/DNS/connection refused映射、聊天状态和ConnectionDialog共用（v0.554）；重试按钮只在 connection 非空且 scopeId 非空时显示（v0.552）；真机验证文件 not-found、目录 not-found、离线 connection failed 的错误态与恢复（docs/FILE-PREVIEW-RETRY.md, FILE-LIST-RETRY.md, OFFLINE-ERROR-RECOVERY.md）。
- 终端实屏验收：v0.538 真机 ANSI 验证 ESC c/ESC E/CSI C/ESC7-8/ESC D；v0.539 ESC M 顶行保留旧行修正且真机 TOP/R0/R1/R2/MREADY；截图 terminal-ansi-real-device-1080.png、terminal-ansi-reverse-index-1080.png。
- 权限 auto 能力：v0.549 RPC catalog仅3项无auto→v0.562 菜单改按Host catalog显示并内置AutoReview(auto)+EXP确认→v0.563 移植auto medium图标/forced-debug验UI+失败回滚→v0.565 在隔离参考Host App插件页临时启用随附 experimental-auto-review bundle，真实catalog4项含auto、/permission auto success、projection AutoReview、UI访问模式自动审查（real截图）；切回workspace-write后禁用bundle恢复3项/基线16 PASS；v0.566 打开权限菜单时刷新Host catalog，插件页启停auto bundle无需重启即反映（日志refresh on open 4项/回3项）；详见 PERMISSION-AUTO-GATED.md。
- 暗色走查最新三屏（v0.492）；UI smoke 历史增长/侧栏动画/启动慢竞态连续修复（v0.472/v0.492/v0.501）；v0.532 增加 dump 3次重试及 SystemUI 自愈。
- 无障碍角色与守卫（v0.571–0.580）：ChatScreen 35/37、RightSidebar 22/22、SidebarDrawer 25/26、Automation 22/22、Plugins 18/18、Trajectory 4/4、Settings 28/33 个 clickable 带 Role；“其余”仅弹层 scrim/无动作装饰。ROLE-AUDIT 扩到 clickable/selectable/toggleable/combinedClickable，当前176 total/168 withRole/8 intentional/PASSED；已接 release.yml（Audit interactive role semantics 步骤 success）。仅源码+编译+uismoke 回归，未 TalkBack/AccessibilityScanner。
- 状态语义/JSON测试（v0.582–0.584）：v0.582 加真实 JVM org.json testDependency，AutoReviewDenialTest +3 函数（总143→146）覆盖根结果与PTC inner的结构化拒绝/非String reason降级/顺序；v0.583 Plugins 5个开关改toggleable（Checkbox/Switch，真机checkable节点8个）；v0.584 自动化/终端/文件预览标签改selectable(selected=…Role.Tab)，轨迹「只看工具」toggleable Checkbox（真机dump selected=true、checkable=true）；ROLE-AUDIT仍176/168/8 PASSED。当前未发现 pointerInput/draggable 等未审计手势处理器。
- 状态实切/映射修正（v0.586–0.591）：v0.586 H map isError gate（只有 isError=true 才识别 AutoReviewDenied）+真JSON测试总147；v0.587 自动化筛选 selected 点暂停后移动、轨迹 only-tools checkbox false↔true；v0.588 contentDescription 加在 selectable/toggleable 链上拆节点实验已回滚未发布；v0.589 右栏终端筛选 selected 移已结束；v0.590 文件预览多 tab A/B 切换 selected 移动；v0.591 自动化新建频率/时区/目标4组12项改RadioButton checked，真机每小时→每天、上海→东京checked移动。ROLE-AUDIT仍176/168/8 PASSED。
- TIFF多页提示（v0.593）：TiffImage.pageCount 默认1，parseTiff 有界环检测扫描 IFD next pointer 链仅计页不解后续像素；预览 imageMeta 多页追加「· 共N页（仅显示第1页）」，真机320B raw 2×1两页 TIFF 显示「320 字节 · 2×1 · 共2页（仅显示第1页）」并留截屏 tiff-multipage-note-1080.png；TiffCompressionTest 新多页 fixture，总测试147→148；v0.595 已实现多页上一页/下一页（每页重新取字节+解码所选页，越界null），真机64×32红/绿两页tiff-pager-page1/2-1080.png，总150单测。
- TIFF 翻页与描述（v0.595–0.596）：多页可上一页/下一页（边界 disabled，越界 null，真机红/绿64×32两页截图 tiff-pager-page1/2-1080.png）；图片多页 contentDescription「图片预览：文件名，第X/N页」随翻页更新；当前 ROLE-AUDIT 179 total / 171 withRole / 8 intentional PASSED（pager 新增2按钮）；总150单测。
- TIFF pager 补验（v0.597–0.598）：边界按钮 uiautomator enabled 属性在首/末页正确翻转（上一页 false↔true、下一页 true↔false，末页再点不动）；负 pageIndex 返回 null 单测，默认页仍解码第1页；当前总151单测。
- TIFF 翻页缓存（v0.599）：同 path 内翻到 index>0 时复用 tiffBytes（remember(path)，watchReload匹配）；真机清 logcat 第1页 fetch 1条，下一页新增 cachedTiffPage 1条（network_fetches=1，总151单测）；切tab/path重置缓存。
- TIFF 状态隔离（v0.600）：pager/cache 五 state 改为 remember(scopeId,path)，切 scope/path 重置从第1页重取，防同 path 跨工作区复用旧 bytes；同 scope 真机翻页仍缓存命中 network1/cached1；总151单测。
- TIFF 按 tab 记页码（v0.602）：WorkspaceFilesPanel fileTiffPages remember(scopeId) Map；initial/onChange 传给 WorkspaceFilePreview，关 tab 删 key；真机 A红/绿两页→翻2/2→开B蓝/黄1/2→点A仍2/2（desc/meta/按钮）；字节缓存不跨tab（A日志network2/cached1）；总152单测。
- TIFF 文件变少回退（v0.603）：记住页解码null且first.pageCount<=index时index归0显示第1页（损坏但页数足仍报错）；cache允许index0复用；真机A两页→记2/2，B打开时A替换单页→点A tab显示6284字节·64×32无pager无错误（tiff-shrink-fallback-1080.png）；总152单测。
- TIFF 回退 helper（v0.604）：TiffDecoder.TiffPageResult + decodeTiffPageOrFirst 可测入口，有效页/越界回第1页/页数足但损坏null/负index null；RightSidebar 改用 helper；单测总153；真机重构复测替换单页回tab成功。
- TIFF 损坏页恢复（v0.606）：error 分支 tiffPageIndex>0 时出现「返回第 1 页」Role.Button，点 index=0 用缓存回第1页；真机第二IFD compression=99→error含点此重试+返回第1页（tiff-corrupt-page-recovery-1080.png）→tap恢复第1/2；日志all3/network1/cached2；当前 ROLE-AUDIT179/171/8；总153单测。

## 仍缺（timeline 8 pending）

1. `gap-settings`：快捷键真正编辑、账号成功导入/登录 UI、可编辑提供商/高级设置、多语言、完整预设编辑器、账号成功路径未验。权限 auto 已由Host catalog动态控制并真机验到切换成功/读回AutoReview/切回（临时启用实验bundle后恢复禁用）；未在auto下执行工具验证review allow/deny/审批或token；另缺账号成功路径等。
2. `gap-files`：xls 旧格式（v0.536 已支持 XML Spreadsheet 2003 文本并给 OLE/BIFF 回退提示，真BIFF仍未解析）；office 样式/图片/合并/嵌套表；XLSX 区域化数字/月名等完整格式；ODS 本地化；TIFF JPEG/CMYK/HDR/异形 predictor（基础多页翻页/缓存/失效回退 v0.593–0.610 已有，复杂压缩多页仍缺）；DOCX 批注锚点/注释仅文本展示、无完整版面/可点击。
3. `gap-terminal`：完整 VT、复杂 ZWJ grapheme 簇宽、pending-wrap 精细光标、设备应答、真机 ANSI；v0.523 已修 CSI C/G/H/f 宽度约束与空格填充；v0.527 支持 ESC7/8 DECSC/DECRC、v0.528 支持 ESC D/E IND/NEL、v0.529 ESC M RI、v0.531 ESC c RIS（终端相关测试共13断言）；v0.538 已真机实屏验证 ESC c/E、CSI C、ESC7/8、ESC D；v0.539 修 ESC M 顶行 RI 保留旧行并真机实屏验 TOP/R0/R1/R2/MREADY（截图terminal-ansi-reverse-index-1080）；v0.607 REP、v0.608 C1子集映射、v0.609 CHT/CBT、v0.613–615 DCS/SOS/PM/APC清除与OSC终止加固、v0.617孤立ST、v0.618 NUL/DEL填充、v0.619未处理ISO控制码忽略、v0.620 ESC c RIS同时清lastPrinted防REP旧字符泄漏（v0.634–635 已通过 ADBKeyboard→PowerShell→真实 cmd PTY 实证 REP/HTS+CHT/OSC/DCS/默认CHT/CBT：aaaa|REP、012345X|HTS+CHT、OSC:XY、DCS:AB、01234567X9|CHT、01234567X9abcdefgh|CBT；截图 terminal-rep-hts-real-1080.png / terminal-osc-dcs-cht-cbt-real-1080.png；C1 char155或raw0x9B经Windows控制台变?仍仅JVM；总测试165）。
4. `gap-motion`：动效、多尺寸、无障碍/自动化验收；录屏覆盖不全。
5. `gap-tools`：每类工具专用卡、终端/搜索专用视图、diff 高亮仅 helper 单测。
6. `accept-screens`：错误态/无障碍/更多 UI 自动化、最新页面暗色/小屏/font1.3 矩阵。已补 v0.544 真机断开 adb reverse 的错误态截图 offline-session-error-retry-1080（加载会话失败：Failed to connect… + 点此重试 Role.Button），恢复 reverse 点击后回 OK；其它错误码/流断线未测；v0.545 文件预览 error 新增「点此重试」Role.Button + reload loading/error重置，真机缺文件 not-found→恢复文件重试→正文/复制按钮回来（截图 file-preview-error-retry-1080）；v0.546 将 not-found/连接超时/权限错误映射成简短中文文案（截图 file-preview-friendly-error-1080，+1测试/135）。
7. `accept-motion`：正常时长/easing、菜单 fade 未量。
8. `gap-plugins`：Host pnpm 停止/回滚保证、请求级进度/取消后的服务端语义、approvedBuilds 受限真机、文件选择器。

## 已知限制 / 残留（不要让下轮误判）

- 权限菜单按 Host catalog 动态（内置3项 + 实验 auto/自动审查，v0.562–565已真机切换/读回并在UI显示自动审查）；仍未在 auto 下实际执行工具验证 review allow/deny/审批/token；失败仍回滚乐观 UI。`commands/execute` 非权限命令在时间线显示 pending/done 的通用文本行（非独立命令卡）。
- 多个「新会话」空白会话为测试残留（例如 session-8d11a550…、session-64dbdf5e… 及新会话空项），当前 UI 无删除；新会话入口当前只看到 composer，未见 Home 工作区/模式菜单，故 v0.504 两菜单仅编译+ui-smoke 回归。
- v0.492 暗色走查只过最新3屏，不覆盖全部页面/小屏；v0.480 后未逐一实测三默认权限对执行行为的影响（Host 设置读写回已验）。
- 发布 workflow 多次出现 GitHub Actions `Build, test and sign` 步挂起十余分钟（v0.494 自动失败后 rerun、v0.497 cancel 后 rerun），遇到时用 REST curl 查 run/job，rerun attempt2 可成功；gh watch 也可能 API 503/TLS timeout，以最终 manifest 为准。













































































































































































































































































































