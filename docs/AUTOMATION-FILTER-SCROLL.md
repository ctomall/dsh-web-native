# 自动化任务筛选条：小屏 + 1.3 字号可横滚 / 自适应高度（v0.219.0，第 110/120 轮）

## 问题

- 补测 360×640dp + font_scale 1.3 + dark 的 automation 时发现：筛选 chips 行没有滚动，
  「全部」文本被屏幕/Row 约束裁成半个（截图旧 28 只显示「全」）。
- `AutomationContent.kt` 的筛选 Row 直接 `Row(modifier = Modifier.height(28.dp))`，四个 chip 在 1.3 字号变宽后超出屏宽被截。
- Tab/chip 高度固定 28dp；1.3 字号 lineHeight 22sp → 28.6dp，也要让高度自适应。

## 改动（AutomationContent.kt）

- import `androidx.compose.foundation.horizontalScroll`。
- 筛选 Row modifier：`Modifier.height(28.dp)` → `Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).heightIn(min = 28.dp)`。
- 每个 chip Box `.height(28.dp)` → `.heightIn(min = 28.dp)`。
- 不改 filterIndex/搜索/任务列表逻辑。

## 真机验证（emulator-5556）

1. 重建安装 → wm720x1280 + density320 + font_scale1.3 + night yes（之前状态）→ 重启 → 46,48 → 自动化(150,339) → 等 1s。
2. 初始 dump（修复后）：`已开启 @[60,264][175,324]`、`已暂停 @[239,264][354,324]`、`已结束 @[418,264][533,324]`、
   **`全部 @[597,264][662,324]`（宽65完整，未裁；旧 dump 642 右界）**；`自动化任务 @[40,152][439,216]`。
   截图 `dark/28-automation-small-1.3.png` 用修复后覆盖（初始即可见全部）。
3. swipe (620,292)→(300,292) 后 dump：已开启 @[40,264][143,324]、已暂停 @[207..322]、已结束 @[386..501]、全部 @[565..642]，全可见；
   截图 `dark/29-automation-small-1.3-tabs-scrolled.png`。
4. 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。
5. 48 单测 + assembleDebug + lintDebug 通过（纯布局，无新增测试）。

## 未做 / 限制

- 只验证 360×640dp+1.3+dark automation 首屏；自动化详情/创建对话框等极端字号未测；
- 无像素 diff；很长的未来 filter 标签可能需要依赖横滚（本轮4个 chip 初始已可全见）。
