# 插件页 header：小屏 + 1.3 字号 下副标题被裁切修复（v0.218.0，第 109/120 轮）

## 问题

- 218 轮极端组合（360×640dp + font_scale 1.3 + dark）plugins 截图（旧 27）发现：
  `安装、启用和配置插件` 副标题下半被裁切、只露上半部分；说明 1.3 字号时 header 固定高度不够。
- `PluginsHeader` 的 Box `height(80.dp)`；内容 Column top padding 28dp + 标题 lineHeight 28sp + spacer 4dp + 副标题 lineHeight 20sp。
  1.3 字号时 lineHeight 按 font scale 放大，超过 52dp 可用高度，被 Box clip。dump 的 bounds 当时只有 27px 高。
- 类似 219 轮 settings tab 宽裁切的同源布局问题（固定尺寸未随系统字号伸缩）。

## 改动（PluginsContent.kt）

- import `androidx.compose.foundation.layout.heightIn`。
- `PluginsHeader` Box：`Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(80.dp)` →
  **`.heightIn(min = 80.dp)`**（1.0 字号时内容恰为 80dp → 布局不变；1.3 时自动长高）。
- 刷新/添加/下拉按钮仍 TopEnd padding top28；副标题 Row 的 question icon 位置随文字行对齐（跨两行自动）。

## 真机验证（emulator-5556）

1. 重建安装 → wm 720x1280 + density320 + font1.3 + night yes → 重启 → 46,48 开侧栏 → 插件 (120,270) → 等 1.3s。
2. dump 前（旧）：`安装、启用和配置插件 @[40,229][373,256]`（高27，被裁）；
   修复后：`安装、启用和配置插件 @[40,229][373,282]`（高53 → 完整显示）；
   `插件 @[40,152][137,221]`、刷新@[469,166]、添加@[567,168]、选择方式@[632,168] 不变；
   `本机插件 239 项 · 已启用 208 · 未启用 31 @[40,478][635,525]`、插件包 29/2/0 @[40,581] 随 header 下移 26px。
3. 截图 `dark/27-plugins-small-1.3.png` 用修复后覆盖：副标题完整，无重叠，列表内容/开关正常。
4. 恢复 font_scale 1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。
5. 48 单测 + assembleDebug + lintDebug 通过（未新增测试，纯布局）。

## 未做 / 限制

- 只验证 360×640dp + font1.3 + dark；更大字号/横屏未测；其它页也使用固定高度 header（automation/settings?）未逐一排查。
- 1.0 字号下采用 heightIn(min80) 仍视为 80dp（内容 self-size 恰好 80）；未做像素 diff 与旧版对比，只据 dump/截图。
- 没有为 1.3 极端组合做自动截图断言（仅手动截图/dump）。
