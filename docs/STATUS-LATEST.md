# 最新接手快照（v0.497.0 / 第 386 进度轮 / 2026-12-23）

> 本文件是自动长跑后的最短当前事实入口。旧 `ACCEPTANCE-SUMMARY.md` / CLOSEOUT-* 的数字多为历史快照，勿当现状。**目标仍未全部达成，goal 保持 active，8 个 gap 叶子未完成。**

## 当前版本 / 质量门

- 最新已发布：**v0.497.0 / versionCode 498**（workflow run `51111597083` 首轮 Build 挂起约11min，cancel 后 rerun attempt2 成功；sha256 `9987901578f987756d86ffb600be02a6a595fbffe0bf14401e74aa7fa482f366`，size 11952310；latest update.json 确认为 0.497.0）。
- JVM 单测 **125**；`:app:testDebugUnitTest :app:assembleDebug :app:lintDebug` 通过。
- `node tools\ui-smoke.mjs`：**16 PASS 行 / exit0**（脚本 `waitForDumpAll` 等插件页三要素，修了列表加载快照竞态）。
- Emulator `emulator-5556`，debug 包 `dev.dsh.webnative.debug`，`adb reverse tcp:53999 tcp:53999`；参考 Host `http://127.0.0.1:53999`，隔离 DSH_HOME `C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace\.tmp\dsh-ref-home`。若 Host 被停，需用 `D:\deepseek\DeepSeek Harness.exe`（ELECTRON_RUN_AS_NODE=1）走 asar 内 bin.js web --no-open --port 53999 + 上述 DSH_HOME 重启；参考 Host 当前 `permission.defaultPreset` 已恢复为 `workspace-write`（显式，等价默认）。
- 工作区 / 分支：`C:\Users\sdkmgj\Documents\deepseek-harness\default-workspace\dsh-web-android`，main。timeline `tree-23fda552dba66d60`，goal `goal-6616c633-f33d-46c6-9282-cd02a78449bc` active/armed（需要 resume 时 update_goal resume）。

## 最近新增（v0.465–v0.480，详情见 README 文档索引 / PROGRESS）

- 后台归档：`ChatUiState.afterArchivingSession` 归档当前会话后切下一个非归档会话/无则 Home，重启不再重开归档空白（v0.469）。
- 设置/权限：**会话默认权限真正可编辑** `permission.defaultPreset`（三内置值，v0.476）；Full access 两入口先弹风险确认须勾选（v0.480）；聊天权限菜单确认后实际调 Host `commands/execute` `/permission <preset>`，失败回滚（v0.482）；Host command/run+done 以「已执行 …」行显示在时间线（v0.484）；已真机确认 Full access 确认后 `/permission danger-full-access` 实际生效并恢复 workspace-write（v0.485）。
- 侧栏：点击工作区行按 cwd 过滤会话 + 同时设为新任务工作区 + 常驻筛选条/空态清除 + 搜索无结果空态；已真实创建临时工作区并验证新会话 cwd（v0.469 记录，清理工作区与目录；有归档 probe 会话残留）。
- XLSX：真实表名 + workbook 标签顺序；列占位；bool；日期/时间 serial（含1904系统、[h]/[m]/[s]累计时长）；百分比/千分位/货币；负数/零分区/会计括号；第4文本分区与 `@`；跳过空行标记；科学计数；分数（v0.483）。**123 单测**。
- PPTX：顶层表格行；演讲者备注；演示顺序；隐藏页标记。DOCX：顶层表格行；批注作者+文本（v0.486）及正文 [批注id] 锚点（v0.489）；脚注/尾注文本（v0.487）与正文 [id] 引用（v0.488）；页眉/页脚文本（v0.493）；XLSX 单元格批注（v0.494）。
- ODS：时间属性回退 `PT12H34M56S`→`12:34:56`、日期 T→空格（v0.464）。
- TIFF：PlanarConfiguration=2 条带（v0.470）与 tiled（v0.471），含每平面 Predictor2；此前 8/16/float32/tiled/多压缩/alpha/orientation 等既有。
- UI smoke 稳定性与 README 文档链接随每版更新。

## 仍缺（timeline 8 pending，不能标 goal complete）

1. `gap-settings`：快捷键真正编辑、DeepSeek 账号成功导入/登录 UI、可编辑提供商/高级设置、多语言、完整预设编辑器。v0.450/474 只读 info 不等于实现。
2. `gap-files`：xls 旧格式、office 样式/图片/合并/嵌套表、XLSX 区域化/会计/科学之外的复杂格式、ODS 显示文本本地化、TIFF JPEG/CMYK/多页/HDR/异形 predictor 等。
3. `gap-terminal`：完整 VT、复杂 grapheme 簇（含 ZWJ emoji 整簇宽）、pending-wrap 精细光标、设备应答、真机 ANSI 核对。
4. `gap-motion`：动效、多尺寸、无障碍与自动化验收；录屏只覆盖关闭/开启部分过渡。
5. `gap-tools`：每类工具专用卡、终端/搜索专用视图、diff 高亮仅 helper 单测。
6. `accept-screens`：错误态/无障碍/更多 UI 自动化与最新页面暗色/小屏矩阵刷新。
7. `accept-motion`：正常时长/easing、菜单 fade 等未量。
8. `gap-plugins`：Host pnpm 停止/回滚保证、请求级进度/取消后的服务端语义、approvedBuilds 受限真机、文件选择器等。

## 本轮已知限制/残留

- v0.482.0 已补：聊天权限菜单在本地乐观 `selectPermission` 后实际调用 Host `commands/execute` 提交 `/permission <preset>`，失败回滚；真机确认 OK 会话从 read-only 切回 workspace-write 并由 Host projection 读回（见 CURRENT-PERMISSION-COMMAND.md）。仍不支持 auto 等动态 preset。
- 若干 archive probe 空白会话（`session-8d11a550…`、`session-64dbdf5e…`）为验证残留，归档计数增加但当前 UI 无删除。
- v0.480 后未人工新建 carry 三种默认权限对实际执行行为的端到端测试；Host 设置读回已确认。
















