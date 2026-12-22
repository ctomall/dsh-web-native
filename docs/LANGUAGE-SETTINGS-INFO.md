# 设置「语言」只读反馈 Dialog（v0.450.0，第 339/452 轮）

- 之前通用设置卡「语言：中文」的 `SettingsDropdown("中文",82.dp)` 使用默认空 onClick，是 no-op；本轮不假装实现多语言，只给出真实状态。
- `GeneralSettingsCard` 新增 `languageDialog` 状态；点「中文」打开 Dialog：
  - 标题「界面语言」；
  - 正文「当前版本仅提供中文界面，英文或其他语言切换尚未接入。修改 Host 的界面语言不会翻译本应用的这些内置文案。」
  - 「知道了」关闭。
- **没有新增语言包/本地化切换**；仍是中文内置文案。只把无反馈下拉改为说明当前限制，避免误导；Host locale 不会改变本应用内置字符串。
- 真机：安装含改动 debug→设置→通用设置→tap 中文 @[818,602]→dump 标题/说明/知道了；截图 `docs/reference/android-screens/settings-language-info-1080.png`；点知道了关闭→重启回 OK。
- 101 单测、assembleDebug、lintDebug 通过；`node tools\ui-smoke.mjs` → 16 PASS 行 / exit0；纯 UI 改动无新增单测。
