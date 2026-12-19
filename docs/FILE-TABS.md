# 右侧文件面板：多文件标签（v0.165.0，第 168 轮）

## 之前

- `WorkspaceFilesPanel` 只有 `previewPath: String?` 一个预览；每次点文件就覆盖，没法保留/切换之前打开的文件（gap-files 多标签）。

## 实现（RightSidebarContent.kt）

- 新 state `fileTabs: List<String>`（与 previewPath 同在一个 `remember`）；局部 `openFileTab(filePath)`：不存在则 append，随后
  `previewPath = filePath`。列表点击文件、搜索结果点击文件都改调 `openFileTab(...)`（目录仍改 path）。
- `previewPath != null` 时调 `WorkspaceFilePreview(..., tabs=fileTabs, onSelectTab={previewPath=it},
  onCloseTab={ closing -> remaining=fileTabs.filterNot{it==closing}; fileTabs=remaining; if(previewPath==closing) previewPath=remaining.lastOrNull() },
  onBack={previewPath=null})`。
- `WorkspaceFilePreview` 签名新增 tabs/onSelectTab/onCloseTab；原「‹ 返回文件列表 + 标题」头下方加 34dp `horizontalScroll` 的 tab 行：
  每个 tab 显示 `substringAfterLast('/')` basename（选中 bgLayer2/labelPrimary，否则透明/labelSecondary），点击切 active，
  右侧 20dp `×` 关闭（关闭当前 active → 切到最后一个剩余 tab，若无 → 返回文件列表）。返回文件列表不清 tabs。
- 单个 preview 的 LaunchedEffect/remember 都按 path 键，切换 tab 就重新读取该 path、watch 也随之重订阅（原逻辑）。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 右栏（1011,66）→「工作区文件」→ 根目录（长路径行省略号）。
2. 点 `_fix_oglocale.py`（200,464）→ 预览：`‹ 返回文件列表`、标题 `_fix_oglocale.py`、1 个 tab `_fix_oglocale.py ×`；
   点「‹ 返回文件列表」（150,50）→ 根目录列表仍在。
3. 点 `_inspect2.py`（200,541）→ 预览 dump：`‹ 返回文件列表`、标题 `_inspect2.py @[859,26][1064,74]`；tab 行
   `_fix_oglocale.py @[37,121][253,169]`、`× @[307,127][325,164]`、`_inspect2.py @[385,121][547,169]`、`× @[601,127][619,164]`。
4. 点第一个 tab（145,145）→ 标题回 `_fix_oglocale.py`，两个 tab 都还在；截图 `chat-v145-file-tabs.png`。
5. 点第一个 tab 的 ×（316,145）→ 只剩 `_inspect2.py` 一个 tab，预览转到了 `_inspect2.py`（标题/内容刷新）；
   再点这个 ×（262,145）→ 返回根目录文件列表（有「刷新」等）。
6. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- 只验证 2 个 .py 文本文件的打开→切换→关闭；图像/SVG/二进制只看 path 通用逻辑，未逐一测。
- tab 状态只在当前 File 面板组合中（关闭右栏/切走可能丢）；没有持久化、没有 tab 数量上限；
- 切换 tab 会重新请求/重新 watch（不缓存各 tab 的滚动位置/加载）；
- 没有在切换 session 时清空 fileTabs（scopeId 变化时仍保留旧 path）；tab 很长时靠横滚，不是省略。
