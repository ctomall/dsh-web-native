# 终端键条：再补 Ctrl+B/F/H/J/K/N/P/Y（v0.175.0，第 178 轮）

## 之前

- 键条已有 Esc/Tab/Ctrl+C/方向键 + Ctrl+D/Z/L/R + Ctrl+A/E/U/W（第 156、177 轮）；仍没有 Ctrl+B/F/H/J/K/N/P/Y。

## 实现（RightSidebarContent.kt）

`listOf(label to sequence)` 在 Ctrl+W 之后、Ctrl+D 之前追加 8 项（同一个 TerminalKeyButton → writeText）：

| 键 | 序列 |
|---|---|
| Ctrl+B | `\u0002` |
| Ctrl+F | `\u0006` |
| Ctrl+H | `\u0008` |
| Ctrl+J | `\u000a` |
| Ctrl+K | `\u000b` |
| Ctrl+N | `\u000e` |
| Ctrl+P | `\u0010` |
| Ctrl+Y | `\u0019` |

仍在横滚行内；追加后需要向右滑才能看到这些键。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 右栏 start：`继续已有终端（2）`，`cmd.exe / exited · 9a9e50e5 · 退出码 9009` 与
   `cmd.exe / running · e432167d`；点 500,1660 attach 到 running 的 e432167d。
2. 键条初始 dump 见 `Ctrl+C/A/E/U/W`；在键行 swipe (1000,2232)→(200,2232) 后 dump：
   `Ctrl+F @[18,2208][110,2256]`、`Ctrl+H @[178..275]`、`Ctrl+J @[343..435]`、`Ctrl+K @[503..597]`、
   `Ctrl+N @[665..762]`、`Ctrl+P @[830..925]`、`Ctrl+Y @[993..1080]`（Ctrl+B 在更左/滑出未截到）。
3. 依次点 (64,2232) Ctrl+F、(226,2232) Ctrl+H、(550,2232) Ctrl+K、(713,2232) Ctrl+N → log：
   `key Ctrl+F sent seq=1 chars`、`key Ctrl+H sent seq=1 chars`、`key Ctrl+K sent seq=1 chars`、`key Ctrl+N sent seq=1 chars`。
4. 截图 `chat-v154-terminal-more-ctrl-keys-2.png`（横滚后键条）。
5. 44 条单测 + assembleDebug 通过（无新增测试）。

## 未做 / 限制

- 仍没有「Ctrl 按下 + 任意字母」的通用修饰模式，也没有 Ctrl+O/Q/R/S/T/V/X/Z 等其余组合（有些已有/有些缺）；
- 只验证 F/H/K/N 的发送日志 seq=1；B/J/P/Y 只看到按钮未点；未核对 cmd 实际编辑行为（Ctrl+J \n 可能等同换行/Enter）；
- 未清理 Host 上的运行中终端 e432167d。
