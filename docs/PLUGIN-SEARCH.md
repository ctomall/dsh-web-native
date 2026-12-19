# 插件页：搜索 / 过滤插件与插件包（v0.173.0，第 176 轮）

## 之前

- 插件页有真实 239 条目 + 29 插件包 + 开关/刷新，但没有搜索过滤（gap-plugins 搜索/过滤）。

## 实现（PluginsContent.kt）

- 新 state `pluginQuery: String`（remember 在页面里）；`LaunchedEffect(pluginQuery)` 把 enabledLimit/disabledLimit 重置为 12、bundlesLimit 重置为 8。
- 目录顶部加 38dp 搜索框（RoundedCornerShape 12、bgLayer1、borderL3）：空时占位文字「搜索插件 / 插件包」，
  `BasicTextField(value=pluginQuery, onValueChange={pluginQuery=it}, singleLine=true, textStyle 13sp/18sp labelPrimary,
  cursorBrush=SolidColor(accent), fillMaxWidth)`；imports BasicTextField/SolidColor/TextStyle。
- `val query = pluginQuery.trim().lowercase()`：
  - `matchesQuery(info)` = query 空，或 title/description/moduleName/entryId 的 lowercase contains query；
  - `allEnabled/allDisabled` 保留原总数；`enabledEntries/disabledEntries` = 过滤后的 matched 列表；
  - summary 原文后追加 ` · 匹配 N 项`（N=enabled+disabled filtered，query 非空时）；
  - 插件包：`allBundles` 原样，`currentBundles` = query 空时全部，否则 name.lowercase 或 description.lowercase contains；
    summary 与列表用过滤后的 currentBundles；
  - query 非空且插件+插件包过滤后都空 → `没有匹配的插件或插件包`（accent 小字/普通 text）。
- 原有开关/显示更多/刷新逻辑照旧（limit 被 query effect 重置）。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → sidebar → 插件；UI dump EditText `text:'' bounds:[85,407][995,533]`；无 query 时
   `本机插件 239 项 · 已启用 208 · 未启用 31`、`插件包 29 项 · 已启用 2 · 已安装 0`。
2. 点搜索框（400,470）→ `input text session`（Gboard 仍在 composing，dump text='') → `input text "%s"` 提交后
   EditText `text:'session'`。
3. dump：`本机插件 239 项 · 已启用 208 · 未启用 31 · 匹配 21 项`；`插件包 5 项 · 已启用 0 · 已安装 0`；
   可见过滤后的插件包 `@deepseek-ai/dsh-headless`、`…sdk-minimal`、`…experimental-session-titles-bundle`、
   `…experimental-session-search`（都含 session 的 name/description）。
4. 截图 `chat-v152-plugins-search.png`。
5. 44 条单测 + assembleDebug 通过（无新增测试）。

## 未做 / 限制

- 仅 lowercase contains 简单过滤（title/description/moduleName/entryId；plugin bundle 只 name/description）；
  无高亮、无搜索历史/防抖/清除按钮；无「按启用状态」筛选项。
- `没有匹配` 空态已实现但本轮未截图验证；query effect 会重置 Show more 的 limit（每次改 query 回到默认 12/8）。
- 只测试了 `session` 一个查询；未测试中文查询、大小写、多关键词/空格。
