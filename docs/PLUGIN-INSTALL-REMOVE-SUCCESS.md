# 插件 installBundle / removeBundle 真机成功闭环（v0.252.0，第 143/160 轮）

## 关键发现：bundle 声明

- app.asar 的官方 `@deepseek-ai/dsh-base` package.json 有：
  `"dsh": { "bundle": { "patch": "./cordis.patch.yml" } }`；且 patch 文件是 `- insert: [...]` 的 YAML 数组。
- 因此写了一个本地 test bundle `F:\dsh-app\dshprobe`（临时，已删）：
  `package.json = {"name":"dshprobe","version":"1.0.0","description":"DSH Android install probe bundle",
  "dsh":{"bundle":{"patch":"./cordis.patch.yml"}}}`；`cordis.patch.yml` 内容 `[]`。
- 参考 host 53999 已带 pnpm 11.25.0 在 PATH（见 PLUGIN-INSTALL-PROBE.md）；Gboard 先切英文后可输入 `./dshprobe`。

## 实际结果（logcat + dump）

1. 打开插件 → + → 输入 `./dshprobe`（dump EditText text 完全一致）→ 安装(845,1032)。
2. **安装成功**：logcat `DshPlugins installBundle returned spec=./dshprobe value=`：
   `{"stage":"enable","target":"dshprobe","enabled":true,"changed":true,"application":"applied",
   ... "packageResult":{"exitCode":0,"output":"...dependencies:\n+ dshprobe link:F:/dsh-app/dshprobe\n... Done in 476ms using pnpm v11.25.0"},
   "bundle":"dshprobe","version":"1.0.0","warnings":[]}`。
   UI：`安装完成：./dshprobe（applied）`；`插件包 30 项 · 已启用 3 · 已安装 1`；行 `dshprobe @[179,1306]`，
   `已启用 · 已安装`，`移除 CLICK @[810,1291][917,1417]`（button 仅 removable 时显示，代码正确）。
3. 点「移除」→ 确认框：`移除插件包？` / `dshprobe` / `将通过 pnpm 卸载此依赖并刷新当前 profile。` /
   `取消 @[655,1287][726,1340]`、`移除 @[810,1287][881,1340]`；截图 `docs/reference/android-screens/plugin-remove-confirm-1080.png`。
4. 确认移除(845,1313) → **移除成功**：logcat value `{"stage":"remove","target":"dshprobe","changed":true,
   "application":"applied","warnings":[],"packageResult":{"exitCode":0,"output":"...dependencies:\n- dshprobe link:F:/dsh-app/dshprobe\n... Done in 639ms using pnpm v11.25.0"}}`；
   UI `已移除插件包 dshprobe（applied）`；listBundles 30→29，enabled3→2，installed1→0；inventory 239。
5. 清理：恢复 profile 原始 package.json（备份，含 `"dependencies": {}`）、删 node_modules/临时 pnpm-lock.yaml/本地 dshprobe 目录；
   app 重启后 OK 会话正常。测试日志保留在 `.plugin-manager/logs/operation-kS62H9`（install）与 `operation-gpb1jo`（remove）。

## 结论 / 限制

- gap-plugins 的 **成功安装 + 成功移除路径已在真机验证**（本地兼容 bundle `dshprobe`，版本 1.0.0，applied，changed true）。
- 仍缺：requestId 安装进度/取消、registry/approvedBuilds/saveExact 选项 UI、本地文件选择器、readOnlyReason；
  仅验证本地 link 包，不验证 npm 包下载；v0.250 的 60s timeout 本轮安装 0.5s 未触发。
