# 正常速度侧栏开启录屏：捕到 1 个中间帧（v0.211.0，第 102/120 轮）

## 之前

- 128 轮正常速度只抓到 253→126 一帧跳变（平均 ~13fps）。
- 194 轮用 animator_duration_scale=5 抓到 37 帧中间状态（11 个亮度值），证明是滑入+scrim渐现，但 5x 放慢不能推断正常时长。
- 本轮在 animator_duration_scale=1 重录，想看看 emulator 是否能抓到正常速度下的中间帧。

## 录制

- `settings get global animator_duration_scale` = 1（未改）。
- force-stop/start → 等 4s → 前台 `screenrecord --size 360x800 --bit-rate 1500000 --time-limit 6 /sdcard/motion-open-normal.mp4`；
  睡 1.2s → `input tap 69 66`（开侧栏）→ 等进程退出。
- 视频 `docs/reference/android-videos/v0.210-motion-open-normal-360x800.mp4`（202,713 bytes）；
  meta: 360×800 h264，imageio 读到 **33 帧 / 2.52s / 平均 12.32fps**（这次 screenrecord 比 6s time-limit 提前结束，未深究）。
- 分析（同 5x）：imageio 逐帧 RGB，采样 (330,400) 右侧 scrim 亮度。

## 结果

```
runs [(0,23,255), (24,24,196), (25,32,126)]
changed [24 (196)]
```

即 0–23 帧关闭态白 255 → **第 24 帧中间亮度 196** → 25–32 帧全开 126。
保存 `docs/reference/android-screens/motion-open-normal/open-023.png`（255）、`open-024.png`（196）、`open-025.png`（126）。
open-024 目视：侧栏已滑出约一半（左边仍裁到约“ARNESS/语”），右侧聊天仍透出但被 scrim 压暗。

## 意义 / 仍未做

- 正常速度也至少有 **1 个中间帧**；255→196→126 亮度序列与 5x 的连续亮度带一致，说明开启不是瞬切，是滑入+scrim渐现。
- 但只有 1 个中间帧（12.32fps 的有效采样丢了大半），无法量化正常 300ms 时长或 cubic-bezier；5x 帧形状只作定性。
- 菜单 fade、tab、dialog、滚动等其它动效仍未录；accept-motion 仍 pending。
- 无代码改动；47 单测、lint/build 沿用。
