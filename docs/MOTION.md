# 交互动效记录（持续补充）

## 已核对的线上规则

来自 `dsh-client-ui-layout/src/client/AppFrame.module.css`（手机端侧栏抽屉）与
`dsh-client-ui-primitives/src/client/MenuSurface.tsx`：

| 动作 | 线上规则 | 安卓实现 |
| --- | --- | --- |
| 侧栏抽屉进入 / 退出 | `.sidebarCol` 由 `translateX(-100%)` → `none`，`transition: transform .3s cubic-bezier(.4,0,.2,1)`；收起时 `visibility:hidden` 延迟 .3s | `updateTransition(ui.sidebarOpen)` + `animateFloat(tween(300, CubicBezierEasing(.4,0,.2,1)))`；`translationX = -(1-frac)*280dp` |
| 侧栏遮罩 | `.drawerMask` opacity 0→1，同一 .3s / 同一曲线；`pointer-events` 仅打开时 auto | 同一 fraction 驱动 `graphicsLayer alpha = frac` + `background rgba(0,0,0,.5)`；fraction>0 时才绘制/点击 |
| 菜单进入 | `MenuSurface` enter fade：40ms ease-out（仅 opacity） | 暂未实现（条件渲染直接出现） |
| 菜单退出 | dismiss fade：80ms ease-in both（`data-menu-phase=replace` 10ms） | 暂未实现（state 切断即消失） |
| 侧栏 reduced-motion | `@media (prefers-reduced-motion: reduce)` 时 transition:none | 暂未接 Android animator scale / 无障碍选项 |

CSS 变量：`--ds-transition-duration-slow = .3s`、`--ds-transition-duration = .2s`、
`--ds-ease-in-out = cubic-bezier(.4, 0, .2, 1)`。

## 本轮验证

- 打开侧栏后 `chat-v7-sidebar-open-animated.png` 与静态对照一致（253,495 B）。
- 打开后按 Android 返回（`adb shell input keyevent 4`）→ 侧栏收起；截图与原聊天基线逐像素一致（363,141 B，mean 0）。
- BackHandler 顺序：菜单开启 → 关菜单；侧栏开启 → 关侧栏；首页 → openChat；否则交给系统。
- 中间帧抓拍不稳定（adb 的 tap/screencap 时间分辨率不够）——代码按线上 300ms 曲线实现，屏幕录制 mp4 的 ffmpeg 解码未成功，下轮再补逐帧证据。
