# 终端 `terminalPlainText` 已支持控制序列矩阵（截至 v0.647.0，168 JVM 单测）

> 更新：v0.627.0 同步 v0.617–626。
> 范围：`DshTerminalClient.kt` 的纯文本/行模型 `terminalPlainText(raw, columns)`。这是 JVM 单测覆盖的模型，**不等于完整 PTY 终端协议**；v0.538 真机实测 ESC c/E、CSI C、ESC7/8、ESC D、ESC M；v0.634 以 ADBKeyboard → PowerShell → 真实 cmd PTY 实证 REP 与 HTS+CHT（`terminal-rep-hts-real-1080.png`）；v0.635 进一步实证 OSC/DCS 清除与默认 CHT/CBT（`terminal-osc-dcs-cht-cbt-real-1080.png`）；v0.636 再实证 TBC 清除默认8后 CHT 跳16 与 ESC c RIS 恢复默认8（`terminal-tbc-cleared-default-real-1080.png`、`terminal-ris-restores-tabs-real-1080.png`）；v0.638 实证 TBC3 清空全部后 tab no-op（`Xbc|TBC3`）与 default=false 时 HTS custom stop（`012345X|HTS-after-TBC3`，截图 terminal-tbc3-clear-all-real-1080.png / terminal-hts-after-tbc3-real-1080.png）。其余新增项仍仅 JVM 单测、无真实 PTY 验收；C1 真实路径遇 Windows `?` 编码限制仍仅 JVM。 v0.644 再以同法实证 HPR/VPR/HPA（terminal-hpr-hpa-real-1080.png、terminal-vpr-real-1080.png）。 v0.648 再实证 IRM 4h插入/4l替换（terminal-irm-real-1080.png）。

## 基础控制 / 字符

- CR/LF 归一、BEL 移除、回车覆盖、退格、固定 8 列 Tab、NUL/DEL 清理。
- NFC 归一、宽字符 2 列占位、代理对 emoji、组合符/变体选择符/ZWJ 不前进列、编辑时清理孤立宽字半格。
- 未处理 ISO 控制码（0x01-0x1F 等、未映射 C1）忽略；raw NUL/DEL 清理；保留内部宽字占位的 U+0000。
- 8-bit C1 映射：0x84 IND、0x85 NEL、0x8D RI、0x9B CSI、0x9D OSC、0x9C ST、0x90 DCS、0x98 SOS、0x9E PM、0x9F APC。

## CSI（ESC [）

- 光标：A 上、B 下、E 下行归零、F 上行归零、H/f 行列、d 行、G 列、C 右移、D 左移；a HPR 右移、e VPR 下移（与 C/B 同语义，v0.642）；` HPA 水平绝对定位（同 G，v0.643）。
- 擦除/编辑：J 清屏（0/1/2/3）、K 清行（0/1/2）、X 删字符位、P 删除字符、@ 插入字符。
- 行：L 插入、M 删除、S 上滚、T 下滚、r 滚动区域。
- 保存/恢复：s/u；ESC 7/8 DECSC/DECRC。
- 模式：?7 DECAWM、4 IRM 插入/替换（CSI 4h/4l，v0.647）、?1049/?1047/?47 交替屏进入/退出。
- 制表：`\t`、CSI I (CHT)、CSI Z (CBT) 默认每8列，并支持 ESC H(HTS) / CSI g(TBC) 自定义/清除，ESC c RIS 恢复默认（v0.628）；CHT/CBT 与 custom stop 交互另加断言（v0.631）。
- REP：CSI b 重复前一可打印字符（默认1，clamp 1..10000，宽字/emoji换行，ESC c 会清 lastPrinted）。
- 其它 CSI 多数被消费/忽略，不保证实现语义。

## ESC 其它 / 字符串

- ESC c RIS：清屏、归零、退出 alt、恢复 autoWrap、清 lastPrinted。
- ESC D IND / E NEL / M RI（顶行反向滚、显式滚动区边界有回归）。
- OSC（ESC ] … BEL/ST 或未终止到末尾）：非贪婪移除，C1 OSC 先映射。
- DCS/SOS/PM/APC（ESC P/X/^/_ …）：到 BEL/ST 或未终止到末尾移除；含 C1 形式。
- charset designation ESC ( / ) 单字符选择与孤立 ST（ESC\ / C1 0x9C）清理。
- ESC c RIS 同时清 `lastPrinted`（防 REP 重复复位前旧字符，v0.620）。
- 未知 ESC 序列：通用回退跳过中间字节并消费 final（v0.625，不泄漏 H/Z/#8）；截断/不完整 ESC 与 CSI 到末尾时吞到输入结束（v0.626）。
- 设备查询/其它未列控制不保证响应或渲染。

## 明确仍缺

- C1 仍无真机 PTY 通过证据：Windows 控制台/ConPTY 将 0x9B/char155 变成 ?；NUL-DEL/ISO controls 等仍仅 JVM。真实PTY已验项见上方范围及 REAL-PTY-VERIFICATION.md。
- SGR 颜色/粗斜体/下划线实际渲染、DEC private 设备应答(DSR/DA)、OSC 8 超链接交互、8-bit 其他 C1、完整 VT 与复杂 grapheme/ZWJ/pending-wrap。
- 测试/证据入口：`DshTerminalTextTest`、`TERMINAL-*.md`、`CHECKPOINT-500.md`。














