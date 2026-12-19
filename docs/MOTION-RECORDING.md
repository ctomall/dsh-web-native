# 动效录屏与帧分析（第一轮，v0.125.0，第 128 轮）

## 背景

`docs/MOTION.md` 里说：之前 screenrecord 的 mp4「本机 ffmpeg 无法解码」，所以只有静态截图/代码规则，没有逐帧证据。
本轮把解码链打通并做了第一轮帧分析；结论是 **accept-motion 仍未完成**（见末尾）。

## 工具

- 给 bundled Python（`C:\Users\sdkmgj\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\python\python.exe`，3.12）
  `pip install imageio-ffmpeg` → 0.8.2，带 `ffmpeg-win-x86_64-v9.0.2.exe`。
- 可以用 `imageio_ffmpeg.read_frames()` 逐帧解码，也可以用 ffmpeg 提取 PNG。
- 之前 load_workspace_dependencies 报 EPERM（unlink python3.dll），本轮改为直接使用已存在的 bundled python 路径。

## 采集

- `adb -s emulator-5556 shell screenrecord --size 360x800 --bit-rate 1500000 --time-limit 8 /sdcard/motion3.mp4`
  在录屏期间：睡 1.2s → `input tap 69 66`（开侧栏）→ 1.6s → `input keyevent 4`（返回关侧栏）→ 1.6s → tap 再开 → 1.6s → 返回再关。
- 产物：`docs/reference/android-videos/v0.125-motion-360x800.mp4`（554,792 bytes，360×800 h264，约 8s）。
- 容器报平均 12.95 fps / 105 frames（imageio 读取）；ffmpeg 提取 PNG 时因非单调 DTS 输出 103 张，
  **ffmpeg showinfo 的 PTS 间隔不规则**（静止段无帧，开合时 16–30ms 一帧），不能按平均 fps 直接换算时间。
  之前 540x1200 版 motion2：94 frames / 10.83 fps；1080x2400 版 motion1：约 6.7 fps。分辨率越小 fps 略高，但仍不是 30/60fps。

## 帧分析（360×800，取 (330,400) 遮罩处的亮度）

- 关闭态 255（白）；完全打开 126（50% 黑遮罩叠加）。
- **关闭动画**（按 ffmpeg 提取的 PNG 序号，close-041..054 已存 docs/reference/android-screens/motion-360x800/）：
  `128,131,149,164,183,199,212,232,238,246,248,251,255` —— 13 个中间亮度值，说明收起是渐变而不是瞬切。
- **开启动画**：f016=253 → f017=126，只抓到一帧轻微变化就到位（中间帧被丢/没采到），无法用它核对 easing 曲线。
- 尝试过：设 `animator_duration_scale=5`（重启后采）用 `screencap` 循环（每张 ~220ms）只抓到 0→.82→1 的 3 个状态；
  后来又设 `animator_duration_scale=1` 录屏。5x 是否有按比例放慢未能确认（截图时序不够精确）。
- 因此：**开合的存在 + 关闭渐变的中间帧**有证；**逐帧对 easing(a) 不符/是否 300ms** 仍无法下结论。

## 本轮产出

- 新增 motion 视频 1 条 + close-041..054 14 张帧图（360x800）。
- 更新 docs/MOTION.md 指向本文件。
- 无代码改动；42 单测沿用上轮通过结果，本轮 docs-only 发布。

## 仍未完成（accept-motion 保持 pending）

- 未录到 30fps 以上的连续帧；开启动画中间帧未捕捉；无法逐帧对照 cubic-bezier(.4,0,.2,1) 和 300ms。
- 菜单 40ms/80ms fade、tab 切换、滚动等其它动效未录。
- emulator 录屏的 PTS 有空档；真实时序要用更稳的抓帧方案（如低分辨率+更低 bitrate/hardware, 或通过 Android 端录屏 API）才能量化。
