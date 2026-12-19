# v0.46.0 工作区文件预览「加载更多」真机验收

此前 v0.39.0 只完成了分页代码与 API 证据，UI 点击路径未跑通。本轮用新增的文件搜索入口重新验证并截图。

## 步骤与证据

1. 在参考工作区根临时创建 `_v46_loadmore_check.txt`（250 行，`v46 loadmore line 1..250`）。
2. 真机（v0.45.0 已安装的 debug 包）：重启 → 右侧边栏 → 工作区文件 → 搜索 icon → 输入 `v46_loadmore_check` → 结果 `_v46_loadmore_check.txt` → 点击结果进入预览。
3. 预览首屏读到 `v46 loadmore line 1...`（每页 200 行，`eof=false`，底部「加载更多」在首屏之外）。
4. 从 y=2200 向上滑到 y=500 共 8 次 → uiautomator 出现 text=`加载更多`，bounds `[84,2421][234,2475]`。
5. 点该按钮 → 900ms 后 uiautomator XML 同时包含 `v46 loadmore line 201` 和 `v46 loadmore line 250`，`加载更多` 消失（`eof=true`）。截图 `docs/reference/android-screens/chat-v46-loadmore.png`。
6. 验收后删除临时文件 `_v46_loadmore_check.txt`，工作区恢复。

## 结论

- v0.39.0 的 `FILE_PREVIEW_PAGE_LINES=200`、`eof=false` 底部按钮、`nextOffset` 二次 read、文本追加与 EOF 收起均工作。
- 本轮无功能代码改动，只做真机验证/证据归档，并按一步一版本发布 v0.46.0。

## 未覆盖

- 多页（>2 页）连续点击、加载中状态、加载更多失败、分页期间的并发刷新、二进制/图片预览。
