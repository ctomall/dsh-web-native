# 侧边栏抽屉 v1（手机端）

基准截图：
- `docs/reference/screens/12-sidebar-live-current-dark.png`（当前会话选中状态；本文档布局依据）
- `docs/reference/screens/06-workspace-expanded-dark.png`（较早状态，多一段「未分组 / 新会话」）
- 测量：`docs/reference/measurements/sidebar-metrics.json`、`sidebar-dom.html`、`brand-svgs.json`
- 实现：`app/src/main/java/dev/dsh/webnative/ui/sidebar/SidebarDrawer.kt` + `ChatUiState.sidebarOpen/toggleSidebar/closeSidebar`
- 对照：`docs/reference/compare/sidebar-v1-side.png`（参考在左，安卓在右）

## 打开 / 关闭

- 点击聊天页左上角 AppFrame 侧栏按钮（28×28 @12,11）→ `ChatUiState.toggleSidebar()`。
- 打开后：全屏 390×844 黑色 50% 遮罩（z70）→ 上方 280×844 抽屉（z71，背景 `#1B1B1C`）。
- 点遮罩 → `closeSidebar()`；抽屉右上角「收起侧边栏」按钮 → 关闭。抽屉本体消费点击，不会穿透到遮罩。
- 打开抽屉会关闭权限/模型菜单。**v1 暂时是瞬开；滑动/淡入动画尚未实现。**
- 抽屉内除收起按钮/新会话按钮外，其余行目前只是可点击占位（尚未接搜索/视图/添加/会话切换）。

## 测量（CSS px；390 宽视口）

- 抽屉宽度 **280**；背景 `rgb(27,27,28)` = #1B1B1C；根内容 padding 6px 8px。
- 顶部品牌：品牌位 [16,24,220,24]；鲸鱼 SVG 24×17.66，viewBox `0 0 23.16 17.04`；官方 wordmark 156×24 viewBox `26 0 156 24`（实现里用 text「deepseek」+ 细边 HARNESS 徽章近似）。
  - 收起按钮 [244,22,28,28]，圆角 8，图标 16，`#CFD3D6`。
- 「新会话」按钮 [12,66,256,38]：radius 12，背景 `#43454A`（= rgb 67,69,74，neutral-bluish-750），1px 白 16% 边框，文字 14/22 500，图标 new-chat-medium 16。
- 全局面板 nav：[8,122,264,100]，3 行，gap 2：
  - 插件 / 自动化任务 / 更多，每行 258×32（x 11），radius 12，padding 5px 38px 5px 9px，gap 6，图标 16，文字 14/22。
  - 自动化任务右侧有 pin 图标（28×28 @241, 色 `#81858C`）。
- 工作区标题条：y 232 高 36；左「工作区」14/20 `#ADB2B8`（x20）；右侧 3 个 28×28 图标按钮 x=179/211/243（gap 4）：search-outline / sliders-two-outline / project-add-outline，色 `#CFD3D6`。
- 工作区列表从 y268 开始；每行高 32：
  - 7 个普通工作区：`erp`, `llama · /home/llama/erp`, `llama · /home/llama/cesi`, `hermes · /home/pro/123`, `llama · /home/llama/odoo-deploy`, `ai-ctomall`, `Ctomall`；首行 y268，之后每行 +36（margin-top 4）。
  - 第 8 行「默认工作区」y520，文件夹为 folder-open，蓝色 `#7AAAFF`；该行右侧有两个 24×24 按钮（ellipsis / new-chat），x213/241。
  - 会话行（默认工作区下）：y554 / 588 / 622 / 656 / 690，行高 32，margin-top 2；文字起点 x42，14/20 `#F9FAFB`，右侧 24×24 ellipsis 按钮 x241。
  - 首行会话（当前会话）背景 `rgba(255,255,255,.08)`、radius 12；文本为「用安卓原生复刻 dsh 手机端」，其余为其后的 4 个会话标题，超长省略。
  - 普通工作区图标 folder-close 16 色 `#ADB2B8`；行内容 padding-left 9，gap 6。
- 底部账号菜单行 [8,802,264,32]：ellipsis 16 + 8 gap + 「更多」14/20；底部还有 4px 余量。
- 关键字体色 token：labelPrimary #F9FAFB、labelSecondary #CFD3D6、labelTertiary #ADB2B8、labelCaption #81858C、accent #7AAAFF；侧栏底色 #1B1B1C。

## 图标 / 资源

- 大部分图标来自 `DshIcons`（line 系列 sprite）。
- 官方鲸鱼标：从线上 `sidebar.brand.mark` SVG 取 path，git 生成 `ui/icons/DshBrand.kt`（viewBox 23.16×17.04，fill）。
- wordmark 的第二张 SVG（156×24，有 clipPath/transform）暂未做成 vector；用文字 + 边框徽章近似 → 品牌行是最明显的差异之一。

## 对照结果与差距

- 与同状态 `sidebar-live` 参考：平均绝对差 **8.82**，**6.3%** 像素 >24（参考图带一个 hover 时出现的「收起侧边栏」tooltip，我们未显示）。
- 已对齐：抽屉宽度/背景/遮罩、品牌位/鲸鱼、新会话按钮、三个导航行、工作区标题与右上三按钮、工作区/会话行的 y 坐标与高、默认工作区蓝 folder 与选中会话高亮、底部更多。
- 主要差距：
  - wordmark 是近似实现（非官方 SVG）。
  - 字体度量（Noto vs Chrome 在 Windows 的 fallback）导致个别文案截断点略不同（如 odoo-deploy 现可显示完整；WhatsApp 标题截断位置略有不同）。
  - 无开合动画；hover/pressed 状态、滚动条、未读/状态点等细节未引入。
  - 旧状态里的「未分组 / 新会话」组没有建模（当前 live 状态没有它）。
  - 抽屉里的导航/搜索/视图/添加工作区/会话操作均为占位。
