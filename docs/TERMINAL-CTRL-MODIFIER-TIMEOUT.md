# 终端 Ctrl 修饰键：5 秒未按键自动取消（v0.177.0，第 180 轮）

## 之前

- 第 179 轮加了 `ctrlArmed` 粘滞 Ctrl：按 Ctrl 后等下一字母发控制码；但若用户误触后不输入，状态会一直 armed 直到手动再点/发送命令。
  这是 TERMINAL-CTRL-MODIFIER.md 的「没有超时/失焦自动取消」限制。

## 实现（RightSidebarContent.kt / TerminalPanel）

- 在 `rememberScrollState()` 后新增：
  ```kotlin
  LaunchedEffect(ctrlArmed) {
      if (ctrlArmed) {
          delay(5000)
          if (ctrlArmed) {
              ctrlArmed = false
              Log.i("DshTerminal", "ctrl modifier timeout armed=false")
          }
      }
  }
  ```
- 行为：armed 进入 5s 倒计时；手动再点 Ctrl（armed=false）或发 Ctrl 控制码会改变 key → LaunchedEffect 取消；5s 到仍 armed → disarm 并记日志。
  无视觉倒计时；键条 label 随状态回 `Ctrl`。

## 真机验证（emulator-5556，参考 host）

1. 重建安装重启 → 右栏 start → attach running e432167d（500,1660）→ dump `Ctrl @[52,2208][106,2256]`。
2. 点 Ctrl (79,2232) → log `DshTerminal: ctrl modifier armed=true`（02:35:18.628）。
3. 等约 6s → log `DshTerminal: ctrl modifier timeout armed=false`（02:35:23.671，约 5.04s 后）。
4. dump label 已回 `Ctrl @[52,2208][106,2256]`（`Ctrl•` 消失）。
5. 44 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 固定 5 秒；无倒计时 UI / Toast（仅 label 改回 Ctrl）；仅测试静置等待超时，未测「5s 内输入字母 / 手动取消时 effect 被取消」的边界；
- 未加入焦点失焦取消（键盘收起等）；Ctrl 模态的其它限制（只 A–Z、整段新增文本丢弃、非 ASCII fallback）仍沿用上轮。
