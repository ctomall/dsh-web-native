# 终端 Ctrl 粘滞修饰：输入框失焦自动取消（v0.210.0，第 101/120 轮）

## 之前

- v0.176.0 加 Ctrl 粘滞 A–Z；v0.177.0 加 5 秒超时；但仍留「失焦取消 Ctrl 等细节」未做（gap-terminal）。
- `ctrlArmed` 只在再次点 Ctrl、发送控制码、发送命令、5 秒超时后清掉。

## 实现（RightSidebarContent.kt / TerminalPanel）

- import `androidx.compose.ui.focus.onFocusChanged`。
- 终端输入 BasicTextField 的 modifier：`Modifier.fillMaxWidth().onFocusChanged { focusState -> if (!focusState.isFocused && ctrlArmed) { ctrlArmed = false; Log.i("DshTerminal", "ctrl modifier lost focus armed=false") } }`。
- 不改其它键条/发送/超时逻辑。

## 真机验证（emulator-5556，参考 host）

1. 重建/安装重启 → 右栏 (1011,66) → running e432167d 卡 (500,1660) → dump `终端` / `Ctrl @[52,2208][106,2256]`。
2. 点 Ctrl (79,2232) → log `DshTerminal: ctrl modifier armed=true` (10:20:00.723)；dump label `Ctrl• @[52,2208][118,2256]`。
3. 点右上「收起右侧边栏」(1027,63) → log `DshTerminal: ctrl modifier lost focus armed=false` (10:20:01.528)；
   dump 回 chat（`OK` 标题）→ 该路径失焦取消已验证。
4. 额外观察：在 armed 时点标题 (150,50)、点 Esc 键 (200,2232)、点输入框后按 back 隐藏键盘——都没有触发失焦日志
   （Compose 的 BasicTextField 在这些操作下仍保持焦点），最后走原有 5s 超时 `timeout armed=false`。这符合 Compose 语义，不是 bug；
   但「点外部空白就取消」在本终端并不存在。
5. 47 条单测 + assembleDebug 通过（未新增单测，UI/焦点路径靠真机 log）。

## 未做 / 限制

- 仅在输入框真正失焦（如收起右栏、组件离开）时取消；点非 focusable 空白/隐藏 IME 不触发（已实测仍 armed 到 5s 超时）。
- 没有为 focus loss 写仪器测试/JVM 单测；仅一次真机 log 验证。
- gap-terminal 其余仍缺：宽字符/光标覆盖（输出去 ANSI 的纯文本）、Ctrl 其它非字母键等。
