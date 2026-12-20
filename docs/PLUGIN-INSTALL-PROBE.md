# 插件 installBundle：带 pnpm 的真实 host 探查与 60s 超时（v0.250.0，第 141/160 轮）

> 后续（第 143 轮 / v0.252.0）：找到 bundle 声明 `"dsh":{"bundle":{"patch":"./cordis.patch.yml"}}`，用本地 dshprobe bundle
> 真机成功 install（applied/changed true/installed1）并成功 remove（installed0）。详见 `PLUGIN-INSTALL-REMOVE-SUCCESS.md`。

## 环境修复

- 原参考 host 53999 的 PATH 无 pnpm（v0.231 失败根因）。本轮找到运行时的 pnpm 11.25.0：
  `C:\Users\sdkmgj\.cache\codex-runtimes\codex-primary-runtime\dependencies\bin\fallback\pnpm.cmd`。
- 用同一 `DSH_HOME=.tmp\dsh-ref-home` 重起隔离 host 53999（把 fallback 加到 PATH），app 重启后 OK 会话正常读取。
  包装脚本在 `F:\dsh-app\.tmp\refhost-start-with-pnpm.ps1`（不属仓库）；host 目前在 53999 监听。
- **注意**：重起参考 host 后，app 的 OK 会话和 UI 冒烟 fixture 仍然正常。

## 真实 installBundle 尝试（通过 app dialog，Gboard 先点地球切英文后输入 ASCII）

1. `pluginprobe` → Gboard 拼成 `plugin probe` → pnpm `ERR_PNPM_SPEC_NOT_SUPPORTED_BY_ANY_RESOLVER`，
   application failed exit1（spec 是纯名称不是相对路径）。
2. `lodash` 首次：pnpm.log 显示 `Done in 13s`，但 app 在 **15s** `SocketTimeoutException: timeout`（rpc 的 readTimeout）。
   重试（缓存已热）1.9s 返回 `exitCode:0`，但 host value：`changed:false, application:"failed",
   error:{code:"not-bundle"}` → 不是 DSH bundle，安装不算成功。
3. 官方 `@deepseek-ai/dsh-headless`（先点 `安装后启用：否`）：host 拒绝，exit1：
   `plugin @deepseek-ai/dsh-headless@0.0.1-rc.1 is incompatible with dsh 0.3.0-rc.4: requirements {"@deepseek-ai/dsh-llm":"^0.0.1-rc.1",...}`。
4. `left-pad`（60s 超时构建后）：7s 返回，pnpm exit0，但 `error:{code:"not-bundle"}`、application failed。

## 代码改动

- `DshApiClient.kt`：`rpc` / `rpcResult` 新增可选 `readTimeoutMs: Int = 15_000`（其它调用不变）；
  `pluginInstallBundle` 和 `pluginRemoveBundle` 使用 **60_000ms**，避免冷 pnpm 安装超过旧 15s 被客户端误报 timeout。
- `PluginsContent.kt`：install/remove 返回日志 `take(400)`→`take(1200)`，能看到 host `error.code` 等诊断。
- 仍未证明成功安装：需要**版本兼容的真实 bundle**或兼容版本包；普通 npm 依赖会 exit0 但 `not-bundle` 被 host 判失败。
- 测试后清理：删除 profile 的 orphan `node_modules`（lodash/left-pad 临时安装产物）、删除 F 盘两个临时 probe 目录；
  profile package.json 仍 `dependencies:{}` / bundles base+web-app；重启 app，OK 会话正常。

## host 返回 schema 补充（第 142 轮查 app.asar）

- `installBundle` result schema：`changed:boolean`；`application: failed | applied | cancelled | restart-required(…)`；
  `stage: remove | install | enable`；`target`；`enabled?`；成功会有 `bundle` / `version` / `pendingBuilds`。
  错误含 `error.code`（not-bundle、incompatible-version、unexpected-package、operation-error 等）与可选 `unmet`。
- schema 文档明确：**若 installed package 「declares no bundle」就回滚（profile files and modules undo）并失败 `not-bundle`**；
  这也解释了为何 lodash/left-pad pnpm exit0 但 host 仍 application=failed：我们的 probe package.json 没声明 bundle。
- 下一步：查清 bundle 声明字段（可能是 package.json 的 dsh 字段，未确认），或找到与 dsh 0.3.0-rc.4 兼容的官方 bundle；
  当前 catalog 的 `@deepseek-ai/dsh-headless@0.0.1-rc.1` 不兼容。尚无成功安装证据。

## 未做

- timeout 60s 的代码未在“再次超过15s的冷安装”上直接复测（left-pad 7s 成功返回）；仅修了已观测的 timeout 原因。
- `removeBundle` 仍未真实触发（没有 installed/removable bundle）；bundle manifest 字段未知，兼容 catalog 未查到。
