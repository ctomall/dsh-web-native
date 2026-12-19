# 交互动效记录（持续补充）

## 已核对的线上规则

来自 `dsh-client-ui-layout/src/client/AppFrame.module.css`（手机端侧栏抽屉）与
`dsh-client-ui-primitives/src/client/MenuSurface.tsx`：

| 动作 | 线上规则 | 安卓实现 |
| --- | --- | --- |
| 侧栏抽屉进入 / 退出 | `.sidebarCol` 由 `translateX(-100%)` → `none`，`transition: transform .3s cubic-bezier(.4,0,.2,1)`；收起时 `visibility:hidden` 延迟 .3s | `updateTransition(ui.sidebarOpen)` + `animateFloat(tween(300, CubicBezierEasing(.4,0,.2,1)))`；`translationX = -(1-frac)*280dp` |
| 侧栏遮罩 | `.drawerMask` opacity 0→1，同一 .3s / 同一曲线；`pointer-events` 仅打开时 auto | 同一 fraction 驱动 `graphicsLayer alpha = frac` + `background rgba(0,0,0,.5)`；fraction>0 时才绘制/点击 |
| 菜单进入 | `MenuSurface` enter fade：40ms ease-out（仅 opacity） | `FadeMenuSlot`（4 个菜单共用）：`AnimatedVisibility(fadeIn(tween(40, cubic-bezier(0,0,.58,1))))` |
| 菜单退出 | dismiss fade：80ms ease-in both（`data-menu-phase=replace` 10ms 未做） | 同 slot：`fadeOut(tween(80, cubic-bezier(.42,0,1,1)))` |
| reduced-motion | `@media (prefers-reduced-motion: reduce)` 时 transition:none | Compose 的 MotionDurationScale 跟随 Android `animator_duration_scale`；实测设为 0 后点击＋150ms 截图已完全打开（mean 26.38），设为 1 时同一时刻仍是关闭态（约 0.01） |

CSS 变量：`--ds-transition-duration-slow = .3s`、`--ds-transition-duration = .2s`、
`--ds-ease-in-out = cubic-bezier(.4, 0, .2, 1)`。

## 本轮验证

- 打开侧栏后 `chat-v7-sidebar-open-animated.png` 与静态对照一致（253,495 B）。
- 打开后按 Android 返回（`adb shell input keyevent 4`）→ 侧栏收起；截图与原聊天基线逐像素一致（363,141 B，mean 0）。
- BackHandler 顺序：菜单开启 → 关菜单；侧栏开启 → 关侧栏；首页 → openChat；否则交给系统。
- 中间帧抓拍不稳定（adb 的 tap/screencap 时间分辨率不够）——代码按线上 300ms 曲线实现，屏幕录制 mp4 的 ffmpeg 解码未成功，下轮再补逐帧证据。

## 第 9 轮补充

- 菜单 fade 落地：`FadeMenuSlot(visible, modifier) { PermissionMenu/ModelMenu/WorkspaceMenu/ModeMenu }`；
  外层 Box 保留对齐/内边距，AnimatedVisibility 负责 40ms in / 80ms out；打开/选中等逻辑未变（`select*` 仍立即把 visible 置 false，由 exit 动画淡出）。
- 实测打开权限菜单 200ms 后截图 `chat-v8-permission-menu-fade.png` 与旧布局位置一致（另见 menuOpaque 改动）。
- reduced-motion：`adb shell settings put global animator_duration_scale 0` → 点击侧栏后 150ms 截图 `chat-v8-reduced-motion-open.png` 侧栏完全打开；恢复为 1 后同样时序仍为关闭态。证明 Compose `MotionDurationScale` 生效，不需要自写开关。
- 仍未验证：逐帧录屏（之前 screenrecord 的 mp4 无法被本机 ffmpeg 解码）。

## 第 128 轮：录屏解码打通与首轮帧分析

详见 `docs/MOTION-RECORDING.md`：pip 安装 imageio-ffmpeg 0.8.2 后 ffmpeg 可解码 emulator screenrecord mp4；
360×800 录屏 105 帧，关闭过渡抓到 13 个亮度中间值（128→…→255）；开启动画只抓到 253→126 的跳变（中间帧丢）。
accept-motion 仍未完成；视频 `docs/reference/android-videos/v0.125-motion-360x800.mp4`、帧 `docs/reference/android-screens/motion-360x800/`。
