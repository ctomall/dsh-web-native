# 终端键条：再补 Ctrl+A / Ctrl+E / Ctrl+U / Ctrl+W（v0.174.0，第 177 轮）

## 之前

- 第 156 轮给键条加过 Ctrl+D/Z/L/R；Ctrl+A/E/U/W 等仍在 gap-terminal「通用 Ctrl 修饰」缺口里。

## 实现（RightSidebarContent.kt）

终端键条 `listOf(label to sequence)` 在 `Ctrl+C` 后追加 4 项（沿用原有 TerminalKeyButton → terminalClient.writeText）：

| 键 | 序列 |
|---|---|
| Ctrl+A | `\u0001` |
| Ctrl+E | `\u0005` |
| Ctrl+U | `\u0015` |
| Ctrl+W | `\u0017` |

原有 D/Z/L/R + Esc/Tab/方向键不变；仍在 `.horizontalScroll` 行内，追加后通过横滚可达。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 右栏：`新建终端 @[206,1121][355,1173]`（另有 1 个 exited 的 9a9e50e5）；点 500,1150 →
   log ws open terminal=e432167d-963d-45de-9939-4e45fe546f99、snapshot、output。
2. dump 键条：`Esc @[52,2208][106,2256]`、`Tab`、`Ctrl+C`、`Ctrl+A @[460,2208][555,2256]`、
   `Ctrl+E @[623,2208][716,2256]`、`Ctrl+U @[784,2208][879,2256]`、`Ctrl+W @[947,2208][1050,2256]`。
3. 依次点 (507,2232)/(670,2232)/(831,2232)/(998,2232) → log：
   `key Ctrl+A sent seq=1 chars`、`key Ctrl+E sent seq=1 chars`、`key Ctrl+U sent seq=1 chars`、`key Ctrl+W sent seq=1 chars`。
4. 截图 `chat-v153-terminal-more-ctrl-keys.png`。
5. 44 条单测 + assembleDebug 通过（无新增测试）。

## 未做 / 限制

- 只加了这 4 个序列；仍没有「Ctrl 按一下 + 任意字母」的通用修饰模式，也无 Ctrl+K/Ctrl+N 等更多组合。
- 只验证 key send 日志（seq=1），未核对 cmd.exe 内的实际编辑行为；这 4 个序列在 cmd prompt 不一定是标准 readline 语义。
- 测试新建的 e432167d 终端还在 Host 上（running）；未清理。
