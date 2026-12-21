# 插件页「插件说明」Dialog（v0.352.0，第 241/300 轮）

- 插件页标题旁 `?`（contentDescription=插件说明）原为 no-op；现在点击打开 Dialog「插件说明」：
  - 本机插件开关会启用/禁用 Host 当前 profile 可管理的插件，只读条目显示原因并禁用开关；
  - 插件包可切换启用/移除；安装可填包规格、Registry、保存精确版本、批准构建脚本包名；
  - 刷新重新请求 inventory/bundles，状态以 Host 返回为准。
  - 底部「关闭」。
- 真机：安装新 debug→左侧栏「插件」→dump 插件说明 DESC @[425,294]→tap → dump 显示说明三段与「关闭」；
  截图 `docs/reference/android-screens/plugin-help-dialog-1080.png`→关闭后 dump 回插件页（本机插件/插件包仍在）→重启。
  当时 Host 返回本机插件 239 项、插件包 29 项（仅作环境记录，不是固定 fixture）。
- 71 单测未增；assemble/lint；未跑完整 ui-smoke。仅说明文档，不改插件启停/安装行为。
