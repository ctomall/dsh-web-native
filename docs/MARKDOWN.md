# 真实消息 Markdown 渲染（v0.16.0）

日期：2026-12-18 · goal round 16

## 问题

v0.14/15 的真实 `session/page` 映射后，assistant 文本仍是带 `**…**`、`[..](<C:/…>)`、`###`、`- `、`![..](…)` 的原文。v0.15 截图中一眼可见。

## 实现（新增 `ui/chat/Markdown.kt`）

- `parseMarkdownBlocks(source)` 不依赖第三方库：
  - ATX 标题 `# / ## / ###`
  - 段落（连续行，blank 分行）
  - `- ` / `* ` 无序列表
  - 图片块 `![alt](url)`（url 去掉 `< >`）
  - ``` 围栏代码块（语言名忽略显示，等宽）
  - `> ` 引用
- `inlineMarkdown(text)` → AnnotatedString：
  - `**bold**` → `FontWeight.SemiBold`
  - `` `code` `` → 等宽 13sp + bgLayer3 背景
  - `[label](url)` → accent + 下划线；`http(s)` 用 `LinkAnnotation.Url`（可点）；本地 `<C:/…>` 路径只着色不可点
  - 链接 label 内嵌套 bold 会递归解析
- `MarkdownContent`：Column 间距 5dp；标题 19/17/16sp、SemiBold；正文 14sp lineHeight 24sp；Bullet 有 14dp 的 `•` 列；Code 12sp 等宽 bgLayer1 圆角 10；Image 显示 18dp 图片图标 + alt 文字（**不加载真图**）。
- `AssistantMarkdown(text)` 从此调用 `MarkdownContent(text)`；无 markdown 的纯文本（样例「你好！…」）仍是单一 Paragraph，字体度量与之前一致。

## 验证

- 重装 debug、进入“湿巾工厂竖屏英文宣传片”会话（与 v0.15 同流程）：截图 `docs/reference/android-screens/chat-v16-markdown.png`。
  - `### 交付文件` → 正常标题（字号加大、加粗），不再显示井号；
  - 7 个文件链接 → accent 蓝色下划线可点，原来的 `[QA 检测报告](<C:/…>)` 原文消失；
  - `**质检：**` / `**重要说明：**` → 真加粗；
  - 项目符号列表正常缩进；
  - 上下文 Stats 仍 1轮117步 / 32.5M / 38%。
- 新单测 `MarkdownTest.parsesHeadingsBulletsImagesParagraphsAndCode`；单测总数 **17**，全过。
- 新增此文档 + v0.16.0 (versionCode 17) bump/CHANGELOG，准备发版。

## 已知限制

- 图片块只是占位（图标 + alt），没加载真实图片（URL 是主机文件路径，模拟器无法访问；未来可接 file route / 服务器）。
- 本地文件链接仅着色，不可点击；http(s) 可点由 LinkAnnotation 默认 UriHandler 处理（未点击验证）。
- 嵌套列表、有序列表、表格、删除线、HTML、软换行合并等未支持；真实当前消息只用到了 heading/bullet/image/bold/link。
- 与网页 Markdown 的段落间距/标题字号的像素级细节未对照（还没有 wipes 的 web 截图基线）。
- 错误 / 过程摘要不是 Markdown（按之前样式）。
