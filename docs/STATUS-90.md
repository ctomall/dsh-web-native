# DSH Web Native v0.90.0 状态（第 90 轮）

前一份基线见 docs/STATUS-80.md；本表只记录 v0.81–v0.89 的新增与仍未完成项。

## v0.81–v0.89 新增

- v0.81.0：模型菜单无 models/catalog 时从 settings `llm-deepseek.models` fallback（DeepSeek-V4.1-Flash / DeepSeek-V4-Pro），无路由时只提示「请先配置 API 密钥」不发送请求；修 sessionSelectModel 缺 Dispatchers.IO 的 NetworkOnMainThreadException；修空 catalog 覆盖竞态。
- v0.82.0：session/selectModel 通用失败 Toast（截断 140 字）。
- v0.83.0：Chat 手动「加载更早的消息」；初始 cap20 后保留 hasMore，beforeSeq 取更早页合并去重；临时 cap1 真机验证 405→666 records，恢复 cap20。
- v0.84.0：用户气泡复制按钮 Toast/log（copied message chars=12）。
- v0.85.0：加载更早后不再自动跳到底部（suppressAutoScrollSize）；临时 cap1 验证显示最早「你好…」。
- v0.86.0：新增 DshWorkspaceClient 读 workspace/follow 首个 baseline（8 个真实 title/path）；Home 工作区菜单真实列表，选 erp 发送后 host session cwd=F:\erp；default-workspace 取代静态默认工作区。
- v0.87.0：selected_workspace 本地持久化（重启 Home 仍显示 erp）。
- v0.88.0：Chat 更多菜单「反馈」打开本复刻仓库的 GitHub Issues（Intent；Chrome 首启向导阻塞了实际页面加载验证）。
- v0.89.0：修 workspace/follow baseline 后 socket 未关闭泄漏（改 close()）。
- 目前 28 条 JVM 单测；versionCode 90；latest update.json 0.89.0，size 11,465,318。

## 仍未完成（保持 goal active）

1. host 无 DeepSeek API key → 成功回答、真实 text-delta/完成回答、成功模型选择无法真机验证。
2. 会话删除/置顶/归档/消息级 fork atSeq 未做；更多菜单「在应用中打开」仍占位；会话搜索取决于 host 索引（当前 disabled）。
3. 设置：语言、模型增删/provider 高级设置、Agent 预设实际切换、远程设备数据、快捷键编辑、导入未做；「打开配置文件」仍占位（openSettingsDocument 曾打开 Notepad 但 RPC 30s 挂起，未集成）。
4. 工作区：workspace/follow 只读 baseline，不 follow 增量/重连；添加工作区 no-op；选择只本地持久化 title。
5. 文件：图片/二进制预览、自动 refresh/watch、真正多文件标签未做；文件搜索截断提示无。
6. 终端：非 xterm（无 DSR/光标/宽字符/完整键盘映射）、无多终端标签栈、terminal/watch 未接。
7. Home：Composer ＋ 仅插入 @ 提示；没有 mention 自动完成/文件选择/附件 picker；Home 模型 fallback 不可选（无路由）。
8. 自动化/插件等仍多静态；动效/多尺寸/无障碍/Compose UI 自动化未系统做完。
9. WS：snapshot 初始化/重放/真正断网重连演练未做；重连退避仅单测覆盖。
