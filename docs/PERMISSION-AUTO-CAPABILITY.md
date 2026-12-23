# 权限 auto 选项的 Host 能力核对（v0.549.0，第 438/551 轮）

- 问题：`gap-settings` 一直记「权限菜单缺 auto」。参考客户端 `dsh-client-ui-permission-presets` 源码里有 `AUTO_REVIEW_PRESET='auto'`、EXP 标记与额外风险确认文案，但是否显示取决于 Host 的 permissionPresets catalog。
- 本轮从 emulator 内已保存的 debug app 连接信息（只读 `shared_prefs/dsh_connection.xml` 的 base_url/cookie；cookie 未输出、未写入文档）向本机参考 Host 发认证 RPC：
  - `POST /api/permissionPresets/catalog`（不是 `permission-presets/catalog`，后者404），body `{"type":"client-request","rpcId":"…","method":"permissionPresets/catalog","payload":{"args":{}}}`；
  - **HTTP200**，结果 `ok:true`，`value`：
    - `options`: `read-only`、`workspace-write`、`danger-full-access`（各 name 同 value），无 `auto`；
    - `defaultOptions`: 同样三项；
    - `defaultPreset: "workspace-write"`。
  - 对照：method 写 `permissionPresets/catalog` + 错传 `_request` 会返回 `gateway/arguments-invalid: unexpected "_request"`。
- 结论：当前参考 Host/此配置不提供 `auto`，所以 Android 菜单只显示 3 项并不是单纯漏画第四项；暂不硬加一个 Host catalog 未提供、也无法真机验证的 auto 按钮。等 Host 配置/版本实际列出 auto 后再按参考 EXP 标签、说明与额外确认接入。
- 本轮未改 app 代码、未调用 `/permission auto`、未改当前会话权限或默认设置；137 单测未变。临时 rpc 响应文件已删除（只含 catalog 无会话内容）。
- 限制：只核对本机参考 Host；不同 Host 版本/实验开关可能返回 auto；尚未实现动态读取 catalog 以显示任意 Host 提供的选项，权限菜单仍是固定三内置项。
