# 真实 PTY 终端控制序列验收方法（v0.634–636 使用记录）

## 前置

- 参考 Host 53999 在线、emulator-5556 已安装 debug app，右侧栏有运行中的 `cmd.exe` 终端。
- 此前只靠 Gboard + `adb shell input text` 向 Compose 终端输入框注入文本为空（见 CHECKPOINT-500 第511轮）；改用临时 ADBKeyboard 后成功。

## 临时 IME 步骤

1. 下载 `ADBKeyboard.apk` 到 workspace `.tmp`（不是项目资源）：`https://raw.githubusercontent.com/senzhk/ADBKeyBoard/master/ADBKeyboard.apk`（测时 17,374B）。
2. `adb -s emulator-5556 install -r ...\.tmp\ADBKeyboard.apk`
3. `adb shell ime enable com.android.adbkeyboard/.AdbIME`
4. `adb shell ime set com.android.adbkeyboard/.AdbIME`
5. 打开右侧栏 → 点 `cmd.exe` 卡片附着 → tap 输入框（此时约 `[400,2330]`）聚焦。
6. 输入文本：`adb shell am broadcast -a ADB_INPUT_B64 --es msg <base64(UTF-8文本)>`；`ADB_CLEAR_TEXT` 可清空；`adb shell input keyevent 66` 发送 Enter。
   - 需先进入 ADBKeyboard 后再聚焦输入框；安装后未连接时首次广播可能不生效，重新 tap 即可。

## 让真实 cmd 输出 ESC 序列

PowerShell 语法不能直接进 cmd；用 UTF-16LE base64 的 PowerShell `-EncodedCommand`（ASCII 外层命令再 UTF-8 base64 喂给 ADBKeyboard）：

```powershell
$ps = 'Clear-Host; $e=[char]27; [Console]::Write("a"+$e+"[3b|REP`n")'
$enc = [Convert]::ToBase64String([Text.Encoding]::Unicode.GetBytes($ps))
$cmd = 'powershell -NoProfile -EncodedCommand ' + $enc
$b64 = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($cmd))
& $adb shell am broadcast -a ADB_INPUT_B64 --es msg $b64
& $adb shell input keyevent 66
```

- `[Console]::Write` 输出的 ESC 控制序列经真实 cmd PTY 到终端渲染；`Clear-Host` 可让截图只剩结果，但会把启动 banner 清掉（ui-smoke 的 terminal 断言会因缺 Microsoft Windows 失败），测后需关闭该终端让 smoke 新建或重新打开含 banner 终端。
- 不能用 `adb input text` 里的 raw ESC；因此采用 PowerShell encodedCommand。
- 不能用 PowerShell 直接 `[char]155` 或 raw stdout 0x9B 验证 C1：经 Windows 控制台/ConPTY 变 `?`（输出 `C1:?1mRED?m`）；C1 仍仅 JVM。

## 已验证真实输出（截图在 docs/reference/android-screens/）

- REP/HTS+CHT（v0.634 `terminal-rep-hts-real-1080.png`，sha 86f80b89…）：`aaaa|REP`、`012345X|HTS+CHT`。
- OSC/DCS/默认 CHT/CBT（v0.635 `terminal-osc-dcs-cht-cbt-real-1080.png`，sha c68ab49a…）：`OSC:XY`、`DCS:AB`、`01234567X9|CHT`、`01234567X9abcdefgh|CBT`。
- TBC/RIS（v0.636 `terminal-tbc-cleared-default-real-1080.png` sha db990c61…、`terminal-ris-restores-tabs-real-1080.png` sha79a4c9b8…）：`12345678        X|TBC`、`a       X|RIS`。

## 测后恢复（必做）

- `adb shell ime set com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME`
- `adb shell ime disable com.android.adbkeyboard/.AdbIME`
- `adb uninstall com.android.adbkeyboard`
- 删除 `.tmp\ADBKeyboard.apk`
- keyevent Back 隐藏键盘；关闭清屏旧终端；force-stop/start app；`node tools\ui-smoke.mjs` 确认 16 PASS。
- 本轮确认默认 IME 已是 Gboard，运行ADBKeyboard已卸载。

## v0.644 新增真机结果

- HPR/HPA：`docs/reference/android-screens/terminal-hpr-hpa-real-1080.png`（68034B，sha256 5c942d1e…）显示 `abc  X|HPR`、`abXdef|HPA`。
- VPR：`terminal-vpr-real-1080.png`（64611B，sha256 1f2f4262…）显示 `a\nb\nc\n\n X|VPR`。

## v0.648 IRM

- 4h 插入 X → Xbcdef|IRM；4l 后替换 Y → Ycdef|REPLACE；截图 	erminal-irm-real-1080.png 70150B sha256 7b1c178f…。

