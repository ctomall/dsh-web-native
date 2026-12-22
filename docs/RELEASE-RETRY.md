# Release workflow：Gradle 瞬时下载/依赖错误自动退避重试（v0.451.0，第 340/453 轮）

- 起因：近期多次发布遇到 GitHub Actions runner 下载 Gradle 8.11.1 得 HTTP 403，或 Maven Central 返回 429（如 `jose4j` / `slf4j-api` / `jdom2` 等），本地构建全绿但 release job 失败，需要人工 `gh run rerun --failed`。
- 修改 `.github/workflows/release.yml` 的 `Build, test and sign` run block：
  - `set -o pipefail`；最多 4 次尝试 `./gradlew --no-daemon :app:testDebugUnitTest :app:assembleRelease 2>&1 | tee gradle-build.log`；
  - 失败后仅当日志匹配 `429|403|Could not (GET|resolve)|Received status code|timed out|Server returned HTTP|Connection reset` 时重试，等待 `attempt*20` 秒（20/40/60）；非瞬时失败立即退出，避免掩盖编译/测试错误；4 次失败退出1；
  - 成功后继续原 `node tools/make-release.mjs` 与发布步骤，其余 workflow 不变。
- 验证：本地 `bash -n`（Git for Windows bash）提取的 run block 语法通过（exit0）；workflow YAML缩进人工检查（run内各行 +2 缩进，后续步骤回到同级）。实际采用该重试逻辑的发布 run 结果以 v0.451.0 release 为准。
- 101 单测、assembleDebug、lintDebug 不变；app 代码无改动。
