# 设置「版本与更新」显示真实客户端版本（v0.363.0，第 252/300 轮）

- 之前 `VersionCard()` 硬编码显示「当前版本：0.3.0-rc.4」（参考网页的旧占位），与安装的 APK 版本不符，容易误导。
- 改为 `BuildConfig.VERSION_NAME` / `VERSION_CODE`，例如 `当前版本：v0.362.0-debug（363）`；release 构建会显示发布版本。
- 真机：安装含修复的 debug（bump 前 0.362.0-debug/code363）→设置→通用设置→下滑到「版本与更新」→
  dump `当前版本：v0.362.0-debug（363）`；截图 `docs/reference/android-screens/settings-version-1080.png`；重启 app。
- 71 单测未增；assemble/lint；未跑完整 ui-smoke。版本字符串来自构建配置，不再伪装成参考网页版本。
