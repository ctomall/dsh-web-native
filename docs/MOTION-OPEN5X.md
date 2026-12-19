# 开启动画：5x animator_duration_scale 录屏抓到中间帧（v0.191.0，第 194 轮）

## 之前

- 第 128 轮（MOTION-RECORDING.md）：关闭侧栏渐变抓到 13 个中间亮度值；开启只抓到 253→126 一帧跳变，无法证明是渐变。
- 当时试过 5x 但用 screencap 循环（~220ms/张）只打了 3 个状态，没录屏。

## 本轮办法

1. `adb shell settings put global animator_duration_scale 5` → force-stop/start（让新 Activity 读新 scale）→ 等 4s。
2. 前台开始 `adb -s emulator-5556 shell screenrecord --size 360x800 --bit-rate 1500000 --time-limit 6 /sdcard/motion-open5x.mp4`；
   睡 1.2s → `input tap 69 66`（开侧栏）→ 等进程退出（约 5.3s 视频）。
3. `adb pull` → `docs/reference/android-videos/v0.191-motion-open5x-360x800.mp4`（450,110 bytes，360×800，h264）。
4. 恢复 `settings put global animator_duration_scale 1` → 读到 1；重启 app 留 chat。
5. 分析：imageio_ffmpeg 0.8.2 read_frames 逐帧 RGB；在 (330,400) 取**右侧被遮罩区**亮度（关闭态≈255 白，全开≈126，
   50% 黑遮罩）；ffmpeg showinfo 取每帧 PTS。脚本留在 F:\dsh-app\.tmp\motion-open5x-analyze.py 与 motion-open5x-pts-and-frames.py。

## 结果

- imageio 读到 **146 帧**，`count_frames_and_secs` 返回 144 帧 / 5.3s；ffmpeg showinfo 有 144 条 PTS（有重复/漏行）。
  meta: 360×800 h264 yuv420p，平均 fps 27.13，duration 5.31。
- (330,400) 亮度按帧分段：
  `0–48:255 → 49–52:253 → 53:170 → 54:159 → 55:146 → 56–57:143 → 58–59:139 → 60–65:137 → 66–67:132 → 68:130 → 69–84:128 → 85–145:126`
  → 从第 49 帧（253）到第 85 帧（126）有约 37 帧中间状态，共 11 个不同亮度值（253/170/159/146/143/139/137/132/130/128/126）。
- PTS 抽样：frame 48 = 2.739311s，49 = 2.7506s，52 = 2.821967s，53 = 2.865422s，55 = 2.901089s，60 = 3.035689s，
  66 = 3.1988s，69 = 3.282278s，84 = 3.693411s，85 = 3.7044s，95 = 4.010867s。
  从 49→85 约 **0.954s 墙钟**（5x 放慢下），说明侧栏是逐步滑入 + 遮罩渐现，不是瞬切。
- 代表性帧保存 `docs/reference/android-screens/motion-open5x/`：
  open-049.png（253 起始）、052.png、053.png（170）、055.png、060.png（137，半开）、066.png、069.png（128）、084.png、085.png（126 到位）。
  open-060 目视：侧栏已滑出大半个宽度、右侧 scrim 变暗、原始聊天内容透出 → 与亮度测量一致。

## 仍未完成 / 限制

- 5x 是**放慢后的墙钟时间**，不能据此断言正常 300ms 时长、cubic-bezier 或官方 easing；只能证明「有连续中间帧」。
- 只录了左侧栏开启动画这一条；菜单 40/80ms fade、tab、dialog、关闭（旧轮有 13 帧）、滚动、其它页面切换仍未系统覆盖。
- imageio 帧数与 showinfo PTS 条数差 2；PTS 有重复/空档，未做精确每帧对齐；
- 亮度只取单个采样点 (330,400)，未逐像素 diff；不是 30fps 录屏（平均 27.13fps，但此条至少覆盖开启动画）。
- accept-motion 仍保持 pending。
