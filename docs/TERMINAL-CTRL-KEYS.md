# 终端键条：更多 Ctrl 组合键（Ctrl+D / Ctrl+Z / Ctrl+L / Ctrl+R）（v0.153.0，第 156 轮）

## 之前

- 软件键盘上方的 xterm 风格键条只有 `Esc / Tab / Ctrl+C / ← ↑ ↓ →`；其它 Ctrl 组合键缺失（gap-terminal）。

## 实现（RightSidebarContent.kt）

终端键条的 `listOf(label to sequence)` 在 Ctrl+C 之后加了 4 项（仍是同一个 `TerminalKeyButton`，走 `terminalClient.writeText(seq)`，写成功打
`DshTerminal: key <label> sent seq=1 chars`）：

| 键 | 序列 |
|---|---|
| Ctrl+D | `\u0004` |
| Ctrl+Z | `\u001a` |
| Ctrl+L | `\u000c` |
| Ctrl+R | `\u0012` |

键条本来就在 `.horizontalScroll(rememberScrollState())` 里，追加后通过横滚可及，不改变行高。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 右侧边栏 → 开始页有 `继续已有终端（1）`（`cmd.exe running · 9a9e50e5`），点终端卡 → attach。
2. UI dump 键条含：`Esc`、`Tab`、`Ctrl+C`、`Ctrl+D @[460,2208][555,2256]`、`Ctrl+Z @[623..717]`、`Ctrl+L @[785..877]`、`Ctrl+R @[945..1039]`。
3. 点 Ctrl+L（830,2232）→ log `DshTerminal: key Ctrl+L sent seq=1 chars`；
   点 Ctrl+D（508,2232）→ log `DshTerminal: key Ctrl+D sent seq=1 chars` + `value type=ack sequence=2`；
   截图 `chat-v136-terminal-ctrl-keys.png`。
4. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只加了 4 个组合；没有 Ctrl+A/E/U/W 等，也没有「Ctrl 修饰键 + 任意字母」的通用输入。
- 只验证序列被发送/ack；没有核对 shell 内的实际行为（Ctrl+D 在 cmd.exe 不一定 EOF）。
- terminal watch 实时观察、退出码筛选等终端缺口仍在。
