# 真实明暗主题 v1（v0.68.0）

## 数据源

- 从 `dsh-client-ui-theme/src/styles/design-platform.css` 解析 :root 浅色与 `body[data-ds-dark-theme]` 深色 alias token（脚本 `parse-theme-vars.cjs`），取当前 DSH 的浅/深 palette。
- 新增 `DshThemePreference.preference`（Compose 状态，system/light/dark）。
- `DshColors` 从固定 val 改成基于 `lightMode` 状态的 getter；深色值保持原采样，浅色取 CSS 值：
  - bgBase/layer1/2/3 #fff；labelPrimary #0F1115、Secondary #61666B、Tertiary #81858C、Caption #ADB2B8；accent #4176E6；error #EC1313；bubble #EDF3FE；buttonPrimaryFill #0F1115 / text #FFF；borderL1/L2/L3 黑 alpha .04/.10/.12；interactiveHover rgba(38,49,72,.06)；menuOpaque #FCFDFE；sidebarBackground #F9FAFB；selectedControl #E9ECF2；newSessionFill #E4EAF4；switchThumb #FFF。
- `DshTheme` 读 `isSystemInDarkTheme` + preference 决定 dark；darkColorScheme 在 composition 里现算，不缓存旧色。
- `SettingsContent` 的 describe 与 selectAppearance 会设置 `DshThemePreference.preference`（保存失败回滚旧 pref）；ChatScreen 的 ui-theme describe 同样设置。
- 屏幕本地固定颜色改成语义 getter/DshColors：SettingsBackground→bgLayer2、FieldBackground→bgLayer3、SelectedControl→selectedControl、SettingsBorder→borderL3；RightCardBackground→bgLayer1、RightCardBorder→borderL3、tab bg→bgLayer2；SidebarBackground→sidebarBackground、NewSessionFill→newSessionFill、selected row→interactiveHover；Automation/Plugins/Settings 主按钮 ink→buttonPrimaryText、switch→buttonPrimaryFill/borderL3/switchThumb；Chat 连接按钮 ink→buttonPrimaryText、预览版 badge 用白字。

## 真机验证

- 启动 dark system；Settings → 浅色 → log `settings/update ok: ui-theme.preference=light`。
- 设置页立刻全白：浅色选中卡片 bg #E9ECF2、文字深色、卡片白底细灰边；截图 `chat-v68-light-settings.png`。
- 返回 Chat 浅色：背景白、标题/正文深色、用户气泡浅蓝 #EDF3FE、错误红 #EC1313、发送按钮蓝 #4176E6、GoalBar 浅灰；截图 `chat-v68-light-chat.png`。
- 随后 settings/update preference=system 还原；重启后回到深色默认。26 单测 + assembleDebug 通过。

## 已知缺口 / 风险（真实视觉）

- 浅色只做了主要 set；自动化插画/部分图标内固定深色、Remote 徽标、warning panel 等仍是深色采样，未全量对照网页浅色。
- 部分原本白 alpha 静态色（如少量 border/overlay）未替换；浅色下可能对比不足。
- system 模式跟随设备 isSystemInDarkTheme; emulator 默认 dark。没有持久化到本地（靠 host ui-theme 读回）。
- `codeFontSize`/`terminalFontSize`/字体族仍未接；系统主题变更只在重组时读取。
