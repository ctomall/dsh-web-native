# Composer：小屏 + 1.3 字号下发送按钮被挤出屏幕修复（v0.223.0，第 114/120 轮）

## 问题

- 补测 360×640dp + font_scale 1.3 + dark 的 chat-keyboard 截图（旧 dark/34）发现：composer 只有 + / 权限 / 模型名，
  **发送按钮（发送消息 32dp）被挤出屏幕右侧**；当时 uiautomator dump 也没有 `发送消息` 节点 → 极端字号下无法点发送。
- `ChatScreen.kt` 的 ComposerCard 底 Row：`Spacer(Modifier.weight(1f))` + 未加权重约束的 `ModelTrigger`
  （widthIn(min=95.dp)，文字 maxLines1 ellipsis，但无 max 宽）；1.3 字号时 DeepSeek-V4.1-Flash 文字较长，
  ModelTrigger 按内容撑宽，weight spacer 被压到 0 后仍超出 Row，将末尾 SendButton 顶出屏幕。

## 改动（ChatScreen.kt / ComposerCard）

- 底 Row 中：
  ```kotlin
  Spacer(Modifier.weight(1f))
  ModelTrigger(state.selectedModel, state.modelMenuOpen, onModelClick)
  ```
  改为
  ```kotlin
  Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
      ModelTrigger(state.selectedModel, state.modelMenuOpen, onModelClick)
  }
  ```
- 这样该 Box 拿到 Row 剩余宽度并限制 ModelTrigger 的最大宽（其 Text 本来 maxLines=1 overflow=Ellipsis），
  SendButton 始终保留 32dp。正常字号下 ModelTrigger 仍右对齐，视觉与原布局相同。
- 不改 SendButton / ModelTrigger 自身实现。

## 真机验证（emulator-5556）

1. 重建安装 → wm720x1280 + density320 + font_scale1.3 + night yes → 重启 → tap composer (300,1060) → 键盘弹出。
2. **修复前**（旧 dump）：只有 `添加文件或调用指令` / `访问模式…` / `DeepSeek-V4.1-Flash`，没有 `发送消息`。
3. **修复后** dump：`添加文件或调用指令 @[64,606][96,638]`、`访问模式，当前：工作区内修改 @[128,606][160,638]`、
   `DeepSeek-V4.1-Flash @[244,596][554,649]`、**`发送消息 @[610,606][642,638]`**；
   EditText `[60,470][658,566]`。→ 模型仍显示且发送按钮在屏幕内可点。
4. 截图 `dark/34-chat-keyboard-small-1.3.png` 用修复后覆盖（目视可见右侧蓝色发送按钮）。
5. 恢复 font1.0 + wm reset→1080x2400 + density reset→420 + night no + 重启确认。
6. 48 单测 + assembleDebug + lintDebug 通过（纯布局，无新增单测）。

## 未做 / 限制

- 只验证 small+1.3+dark 的 keyboard 状态；1.0 或正常字号下以 UI 冒烟为准；更极端字号/更短屏未测。
- ModelTrigger 在极端字号可能被截断显示（ellipsis）但这是可接受；无新增像素 diff 断言。
- 只修此 composer；其它“未加权内容挤掉末尾按钮”的布局未系统排查。
