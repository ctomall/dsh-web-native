# Home 顶部右侧边栏按钮（v0.77.0）

- 之前 HomeContent 右上角的 `panelLeftOutlineRegular` 图标 Box `.clickable {}` 是占位。
- 现在 `.clickable { onStateChange(state.openRightSidebar()) }`，与 ChatHeader 的右侧边栏按钮一致，进入现有 RightSidebarContent「开始」页（工作区文件/新建终端/更多工具）。
- 真机：Chat→右栏→更多工具→创建你的插件 → Home（布局右上有 content-desc「打开右侧边栏」bounds [1068,51][1116,99]）→ 点击 → uiautomator 文本「开始 | 工作区文件 | 浏览会话工作区的文件 | 新建终端 | 在会话工作区运行命令 | 更多工具」。
- 26→28 单测已过；assembleDebug 通过。

## 未做

- Home 其它 no-op：搜索框/工作区「添加工作区…」、Composer 左下「添加文件或调用指令」、模型/权限边界等仍未实现；这里只接了右上按钮。
