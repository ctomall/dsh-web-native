# 设置 → 远程连接：设备管理接真实 deviceHub/list（v0.136.0，第 139 轮）

## 之前

- `RemoteDevicesSection` 是写死的假数据：「Windows 上的 Chrome」在线 + 当前设备 + 2026/12/18 21:08，和真实 Host 无关。

## 数据（CDP 实测）

`deviceHub/list {}` → `{hostId, currentDeviceId, devices:[{id,kind,model,platform,platformVersion,
browser:{name,version},states:[{source,status}],lastLoginAt}],pollIntervalMs:2000}`。
Chrome 页面调用时 currentDeviceId=`5e922555-…`、devices 2 个（browser Pixel 8 Android Chrome 131 live；phone sdk_gphone64_x86_64 Android 16 preparing）。

## 实现

- 新 data class `DshDeviceInfo(id,kind,model,platform,platformVersion,browserName,statuses,lastLoginAt)`、`DshDeviceList(currentDeviceId, devices)`；
  `DshApiClient.deviceHubList()` → `deviceHub/list` 解析上述字段（states→statuses）。
- `RemoteSettingsTab(connectionUrl, connection)`（调用点传 connection）新增 `devices/currentDeviceId/devicesError`；
  `LaunchedEffect(connection)` → deviceHubList → log
  `DshSettings: deviceHub/list ok: devices=2 current=null states=live,preparing`；失败红字。
- `RemoteDevicesSection(devices, currentDeviceId, error)`：空 → 暂无设备；有 → 每设备一行 `DeviceRow`：
  - 标签：有浏览器名 → `"${Platform} 上的 ${browserName}"`（如 Android 上的 Chrome）；否则 `"${Platform} · ${kind}"`（如 Android · phone）；
  - 状态徽标：live→在线（绿）、preparing→准备中（黄）、其它原样；id==currentDeviceId → 追加「当前设备」蓝徽标；
  - 「最近登录」= lastLoginAt 按 `yyyy/M/d HH:mm` 格式化；
  - 辅助函数 `deviceDisplayLabel()` / `formatDeviceTime()`。

## 真机验证（emulator-5556，参考 host）

1. 安装重启 → 设置 → tab 条左滑 → 点「远程连接」。
2. log `DshSettings: deviceHub/list ok: devices=2 current=null states=live,preparing`（app 的请求 currentDeviceId 为 null）。
3. UI dump：`设备管理`、`Android 上的 Chrome`、`在线`、`最近登录`、`Android · phone`、`准备中`、`最近登录`；
   截图 `chat-v126-remote-devices.png`。假数据「Windows 上的 Chrome / 2026/12/18 21:08」不再出现。
4. 43 条单测 + assembleDebug 通过（无新增单测）。

## 未做 / 限制

- app 的 deviceHub/list 响应 `currentDeviceId` 为 null →「当前设备」徽标这里没显示（Chrome 页面调用时有值）；
- 没做 `deviceHub/requestLogout`（设备登出）或 `remoteAccess/follow` 的实时刷新（pollIntervalMs=2000 未轮询）；
- 没用 model/platformVersion 展示详细设备信息；非浏览器设备标签简单显示 `Android · phone`；
- 远程连接 tab 的其它卡片（配对、地址、警告）仍是原静态视觉。
