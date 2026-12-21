# 模型列表折叠（v0.349.0，第 238/300 轮）

- `ProviderModelsSection`（设置→模型→DeepSeek API）的「模型」标题行从 no-op 改为可折叠：
  - 初始展开（与原界面一致）；点标题折叠/展开；
  - 折叠时隐藏模型行（deepseek-flash、deepseek-v4-pro）、删除按钮、notice、添加模型按钮；chevron 旋转 -90° 表示折叠，展开回 0°。
- 真机：设置→模型 tab→dump 初始 `deepseek-flash`, `deepseek-v4-pro`, `添加模型`；点「模型」标题 @[95,966] →
  重新 dump 仅余标题（模型行/添加模型消失）；截图 `docs/reference/android-screens/model-section-collapsed-1080.png`；再点展开，
  三行恢复；重启 app。
- 71 单测未增；assembleDebug/lintDebug 通过；未跑完整 ui-smoke。仅本地折叠状态（不写 Host 配置），不修改模型数据。
