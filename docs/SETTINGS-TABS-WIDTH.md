# 设置 tabs：小屏 + 1.3 字号下宽度自适应（v0.216.0，第 107/120 轮）

## 问题

- 218 轮极端组合（360×640dp + font_scale 1.3 + dark）的 settings 截图发现「Agent 预设」tab 文本右缘被裁切。
- SettingsTabStrip 的 tab Box 用固定宽度：通用设置 108dp / 模型 108dp / Agent 预设 121dp / 远程连接 108dp；
  1.3 字号时空 icon(16dp)+Spacer(8dp)+文字 超出 121dp 被 clip。Row 已有 horizontalScroll，但 clip 在 tab 内部。

## 改动（SettingsContent.kt）

- `SettingsTabStrip` 内 tab Box：`.width(tab.width)` → `.widthIn(min = tab.width)`（`widthIn` 已在 import 里）。
- Row 原 `.horizontalScroll(scrollState)` 不变 → 需要时 tab 按内容变宽超出视口，可在 tab 行内横向滚动查看。
- 不改其它设置卡片/字体/颜色。

## 真机验证（emulator-5556）

1. 重建安装 → `wm size 720x1280` + `wm density 320` + `font_scale 1.3` + night yes → 重启 → 46,48 → 更多110,1228 →
   设置86,980 → 等 1s。初始 dump 仍 `Agent 预设 @[530,130][720,190]`（viewport 边缘，属横滚正常）。
2. swipe (620,160)→(300,160) 后 dump：`模型 @[92,130][169,190]`、`Agent 预设 @[272,130][462,190]`（宽 190dp）、
   `远程连接 @[528,130][681,190]`；截图 `dark/26-settings-small-1.3-tabs-scrolled.png`：完整 Agent 预设与远程连接可见，无裁切。
3. 初始截图 dark/25 用修复后的构建重截（覆盖旧问题图）；ACCEPT-DARK-THEME.md 第219轮修复记录。
4. 恢复 font1.0 / wm reset 1080x2400 / density reset 420 / night no / 重启确认。
5. 48 条单测 + assembleDebug + lintDebug 通过（未新增单测，纯布局）。

## 未做 / 限制

- 只验证了 font_scale 1.3 + 小屏；更大字号、横屏、长更多语言标签未测。
- 初始视口仍不会自动把当前选中 tab 滚入可见；没有 selected-tab scroll-to-visible。
- 其它页的极端组合仍测试不全；不改变无裁剪窗口的已有视觉宽度。
