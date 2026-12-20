# 插件页：installBundle API + 安装插件包对话框（v0.230.0，第 121/140 轮）

## 背景

gap-plugins 的「添加插件 / installBundle」缺失；此前插件 header 的 + 与下拉按钮都是 `clickable {}` no-op。
本轮补上最小可用的安装入口（API + 对话框 + 空输入校验 + 刷新链路），不声称已验证真实安装成功。

## 改动

- `DshApiClient.kt` 新增：
  ```kotlin
  suspend fun pluginInstallBundle(spec: String): JSONObject = withContext(Dispatchers.IO) {
      rpc(
          "pluginManager/installBundle",
          JSONObject().put("spec", spec).put("options", JSONObject()),
      )
  }
  ```
  复用现有 `/api/<method>` RPC envelope 与 Cookie；`rpc` 校验 `ok`，返回 `value` JSONObject（非 object 则为空对象）。
  默认 `options={}`（enabled 默认 true，未带 requestId/registry/approvedBuilds）。
- `PluginsContent.kt`：
  - 新状态 `addOpen/addSpec/addBusy/addMessage`；`PluginsHeader(onRefresh, onAdd)`；
    「添加插件」`contentDescription` 的 + 和「选择添加插件方式」下拉两个按钮都 `clickable(onClick = onAdd)`（之前为空操作）。
  - 点击后打开 `PluginInstallDialog`（Compose `Dialog`）：标题「安装插件包」；说明 npm 包名或本地路径；
    BasicTextField（占位「包名或本地路径」）；消息行；「取消」「安装」按钮，busy 时禁用。
  - `installBundle()`：trim 后空 → `addMessage="请输入包名或本地路径"` 不调用 host；无 connection → 提示；
    否则对 `DshApiClient(conn).pluginInstallBundle(spec)` 发起请求，写 `Log.i("DshPlugins","installBundle returned ...")`；
    成功关闭 dialog、清输入、`pluginActionMessage="安装完成：<spec>（<value 前120字>）"`、`refreshKey += 1` 重载清单；
    异常显示「安装失败：<message>」并 `Log.w`。
- 无新单测（Compose 对话框/网络，纯 UI 绑定）。

## 真机验证（emulator-5556，light/font1.0/1080x2400，debug 包）

1. `:app:testDebugUnitTest`、`:app:assembleDebug` 通过后安装重启。
2. 开侧栏 (69,66) → 插件 (150,360) → dump：
   `添加插件 DESC @[879,221][921,263]`、`选择添加插件方式 @[964,221][1006,263]`、插件清单 239。
3. tap + (900,242) → dump：`安装插件包 @[162,949][379,1012]`；说明文字；
   `取消 @[655,1372][726,1425]`、`安装 @[810,1372][881,1425]`；EditText bounds `[194,1199][886,1325]`。
4. 空输入 tap 安装 (845,1398) → 对话框未关闭，出现 `请输入包名或本地路径 @[162,1300][485,1348]`（校验生效，未发 RPC）。
5. tap 取消 (690,1432) → dialog 关闭、`本机插件 239 项 · 已启用 208 · 未启用 31` 页仍在；重启回 chat。
6. 截图 `docs/reference/android-screens/plugin-install-dialog-1080.png`（打开态）。

## 失败路径补验（第 234 轮，v0.231.0）

- 用非存在 spec 实际调用（Gboard 把纯字母拆成 `definitely missing plugin`，仍是无效 spec）：
  host 同步返回 `{"stage":"install","target":"definitely missing plugin","enabled":true,"changed":false,
  "application":"failed","packageResult":{"exitCode":1,...}}`——host 报 `pnpm` 不是可执行命令。
  这是参考 host 的环境限制（PATH 无 pnpm），不是 UI。
- 发现首版 UI 只判 RPC ok 就把 `application=failed` 当成功关框并写「安装完成」；已改 installBundle 结果处理：
  `application == "failed" || packageResult.exitCode != 0` → 留在 dialog，显示
  **`安装失败（install / failed / exit 1） @[162,1300][681,1348]`**，并 Log.w 诊断；成功才关闭/刷新。
- 修复后安装重启复验：dialog 保持打开、错误文字完整、取消/安装按钮仍可用；截图
  `docs/reference/android-screens/plugin-install-error-1080.png`。重启回 chat。
- 这确认了 API 调用与错误路径真实可达；**仍未证明成功安装**（host 缺 pnpm）；removeBundle 仍缺。

## 选项：安装后启用（第 128/140 轮，v0.237.0）

- `DshApiClient.pluginInstallBundle(spec, enabled: Boolean = true)` 的 `options` 从 `{}` 改为 `{"enabled": enabled}`。
- `PluginsContent` 新增 `addEnabled` 状态（每次打开对话框重置 true）；`PluginInstallDialog` 新增「安装后启用：是/否」勾选行
  （点击切换，busy 时禁用）；调 API 时传入 addEnabled；重新打开对话框恢复默认「是」。
- 真机验证（emulator-5556，light/font1.0/1080x2400）：安装重启 → 侧栏69,66 → 插件150,360 → +900,242 → dialog dump：
  安装插件包 @[162,906][379,969]、**安装后启用：是 @[230,1314][477,1367]**、取消/安装；
  tap 勾选行 (300,1340) → dump **安装后启用：否** → 再 tap → 恢复 **是**。
- 截图 `docs/reference/android-screens/plugin-install-dialog-1080.png` 更新为带启用选项的新对话框。
- 限制：只验证选项的 UI 切换；无成功安装返回（host 缺 pnpm）；未对 `enabled=false` 的失败返回/stage 做额外真机确认。

## saveExact：保存精确版本（第 147/160 轮，v0.256.0）

- `DshApiClient.pluginInstallBundle(spec, enabled=true, saveExact=false)`：options 同时 put `enabled` 与 `saveExact`。
- `PluginsContent` 新 `addExact` 状态（每次打开 false）；`PluginInstallDialog` 新第二行「保存精确版本：是/否」（点击切换，busy 禁用）；
  调 API 传 addExact。
- 真机（light/font1.0/1080x2400）：dialog dump `安装后启用：是 @[230,1276][477,1315]`、
  **`保存精确版本：否 @[230,1351][513,1404]`**、取消/安装；tap (300,1377) → dump **`保存精确版本：是`**；截图
  `docs/reference/android-screens/plugin-install-dialog-1080.png` 覆盖为双选项版；重启后默认应回否。
- 限制：只验证 UI 切换与 options 传参代码；未在真实安装中读取 saveExact 的持久化效果（v0.252 的 dshprobe 已成功删除清理），
  未复测小屏+1.3+dark 加第二选项后的布局。

## 未做 / 限制（v0.230 初始记录；部分已被后续 v0.252/0.256 验证覆盖）

- **没有实际调用成功的 installBundle**（会修改参考 host 的 profile / 安装依赖；不拿真实 host 冒险）。
  因此真实返回值结构、耗时（现有 rpc readTimeout 15s）、安装中进度/cancel（需要 requestId + install-log/waitForInstall）、
  失败场景 UI 文案只按一般 Throwable 处理，未真机确认。
- 没有 removeBundle 按钮/API（v0.238 已加，v0.252 已真机验证）；没有「添加插件方式」菜单（按 + 或 ▾ 都开同一对话框）；
  没有本地文件选择器（只接受手输路径/npm spec）；readOnlyReason 已在 v0.271 解析；saveExact 在 v0.256 已加选项；
  registry 在 v0.272 已加可选输入；仍缺 approvedBuilds 选项。
- 测试未新增单测；旧 48 条通过。

## Registry 可选输入（第 162/180 轮，v0.272.0）

- `DshApiClient.pluginInstallBundle(spec, enabled=true, saveExact=false, registry: String?=null)`：非空 registry.trim() 才写入
  `options.registry`（空则保持省略，让 host 使用配置源）。
- `PluginsContent` 新增 `addRegistry` 状态（打开重置空），`PluginInstallDialog` `verticalScroll(rememberScrollState())` +
  下方可选输入框 `Registry（可选，默认用配置源）`；调用时 `addRegistry.ifBlank { null }`。
- 真机（light/font1.0/1080x2400）：安装对话框 dump：安装后启用：是@[230,1221][477,1260]、保存精确版本：否@[230,1296][513,1349]、
  取消@[655,1508][726,1561]、安装@[810,1508][881,1561]；第二个 EditText @[188,1361][892,1487]（包名框 @[194,1063][886,1189]）。
  截图 plugin-install-dialog-1080.png 更新（含 Registry 占位文案）；verticalScroll 使极端小屏可滚动。
- 极端 wm720x1280+density320+font1.3+night yes：对话框目视含两 checkbox+Registry+取消/安装完整，无裁切；覆盖 dark/35 截图
  （143217 bytes）。注：该次 uiautomator 自身 UiAutomation 连接超时（app 未崩溃），改以 screencap 目视确认；随后恢复
  light/font1.0 并确认 OK 会话/DeepSeek-V4.1-Flash。
- 限制：未在真实安装中用非空 registry 验证 host 实际从该源解析（只验证 options 传参代码与 UI/布局）；未测滚动手势本身。

## approvedBuilds 可选输入（第 164/180 轮，v0.274.0）

- `DshApiClient.pluginInstallBundle(..., registry, approvedBuilds: List<String> = emptyList())`：非空时 options 放 `approvedBuilds` JSONArray。
- `parseApprovedBuilds(raw)`：按逗号/换行拆分、trim、去空、去重；`PluginInstallOptionsTest` 两条单测 → 总 **54 单测**。
- 对话框 Registry 下方新增第三输入框 `批准构建脚本（可选，逗号分隔包名）`；打开/安装成功重置。
- 真机 fresh emulator：对话框有 3 个 EditText（spec @[194,1007][886,1133]、registry @[188,1305][892,1416]、approved @[188,1416][892,1542]），
  取消/安装按钮正常；`plugin-install-dialog-1080.png` 覆盖（247257 bytes，含两个可选字段）。
- 限制：未触发 host pendingBuilds/approvedBuilds 真实批准构建流程；极端小屏+1.3dark 未因第三字段重新截图验证（verticalScroll 已存在）；
  fresh emulator 前两次 ui-smoke 有超时（more-menu/settings/automation）第三次 16 PASS行 exit0；已恢复 light/font1.0/1080x2400/420/night no。
