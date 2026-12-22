# 模型条目行 chevron 展开详情（v0.439.0，第 328/441 轮）

- 之前 `SettingsContent.ModelEntryRow` 左侧的名称/chevron 区域中 chevron 是 `.clickable {}` no-op；右侧删除按钮已有 `onDelete`。
- 现在 `ModelEntryRow` 内部 `expanded by remember(name)`；点击 chevron 切换：
  - chevron 旋转 -90°↔0°，无障碍描述「展开模型 $name」/「收起模型 $name」；
  - 展开在行下方显示：`模型 ID：$name · 提供商：deepseek-official · 已启用/已停用`（enabled 参数取当前模型状态）。
- 仅为只读信息展开；不改变 API 密钥、模型启用状态或删除行为；删除按钮与 `onDelete` 保持原样。
- 真机：设置→模型 tab→`deepseek-flash` 行 chevron @[853,1101]→dump `DESC=收起模型 deepseek-flash`、`模型 ID：deepseek-flash · 提供商：deepseek-official · 已启用`；截图 `docs/reference/android-screens/settings-model-row-expanded-1080.png`；再点折叠→`DESC=展开模型 deepseek-flash` 且详情文本消失；重启回 OK。
- 94 单测、assembleDebug、lintDebug 通过；`node tools\ui-smoke.mjs` → 16 PASS 行 / exit0（纯 UI 改动无新增单测）。
