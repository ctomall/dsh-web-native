# 聊天页「更多操作」菜单（顶栏 ⋯）

- 参考：`docs/reference/screens/16-chat-more-menu-dark.png`
- 测量：`docs/reference/measurements/chat-more-menu.json`（`probe-chat-more4.mjs`）
- 实现：`ChatMoreMenu` / `MoreMenuRow` / `MoreMenuSeparator` / `sessionMarkdown`（ChatScreen.kt）
- 台账：`ChatUiState.moreMenuOpen` + `toggleMoreMenu()`、`dismissMenus()`、`openHome()/openChat()`、`toggleSidebar()` 等都会关闭它。
- 对照：`docs/reference/compare/chat-more-v1-side.png`（左参考右安卓；mean abs 13.75 / 10.3%，聊天基线本身 12.47，属字体噪声级别）

## 几何（390×844 CSS px）

- 菜单 `[204.1, 43, 173.9, 191]`，圆角 16，padding 4，`menuOpaque #26262B`，0.5px 白 16% 描边。
  - 等价：`Modifier.align(TopEnd).padding(end=12.dp, top=43.dp)`，宽 173.9 高 191。
- 行 165.9×34，圆角 12，水平 padding 8；icon 16、text 13/20（实现字号略缩到 12.2 以在 Noto 宽度下放下 “复制会话为 Markdown”）、gap 8。
- 两项之间的分隔：6.5 高的区域内一条 0.5px 线。顺序与间隔：

| # | 文案 | 左图标 | 右图标 |
| --- | --- | --- | --- |
| 1 | 复制会话为 Markdown | copy | — |
| 2 | 下载 Session 日志 | download | — |
| 3 | 复制 Session ID | copy | — |
| | 分隔 6.5 | | |
| 4 | 在应用中打开 | open-in-new | chevron-right 14 |
| | 分隔 6.5 | | |
| 5 | 反馈 | paper-plane | — |

- 参考里图标都来自线上 sprite，本实现中 copy 用 `DshIcons.copyOutlineRegular`，其余 4 个用 Material Icons 近似（Download / OpenInNew / Send / ChevronRight）；`OpenInNew`/`Send` 会有 deprecated 警告，可后续换 AutoMirrored。

## 状态 / 交互

- 点击聊天页顶栏 ⋯（`contentDescription = 更多操作`，28×28 @314,11）→ `toggleMoreMenu()`，与其它 popover 互斥。
- 菜单用 `FadeMenuSlot`：进入 40ms ease-out、退出 80ms ease-in。
- 全屏 scrim：点外部 → `dismissMenus()`；`BackHandler` 也会先关菜单。
- 动作：
  - 复制会话为 Markdown → `LocalClipboardManager.setText(AnnotatedString(sessionMarkdown(state)))`，关闭菜单。
  - 复制 Session ID → 复制 `session-<hash>`（占位 ID），关闭菜单。
  - 下载 Session 日志 / 在应用中打开 / 反馈 → 目前只关闭菜单（**未实现真正动作**）。
- 实机：uiautomator 按 content-desc=更多操作 点击 → 250ms 后截图 `chat-v9-more-menu.png`；点第一项（adb tap 873,192）→ 300ms 后 uiautomator 中已不含菜单文字。`adb shell cmd clipboard get` 无实现，剪贴板内容未通过 adb 单独验证。

## 下轮

- 下载 Session 日志（写 Downloads / 分享）、在应用中打开、反馈入口；
- 「会话面板」按钮（会话右侧的环境/文件面板）、轨迹 tab、其它页面。
