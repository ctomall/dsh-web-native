# Android lint 首次通过 + 修复真实配置问题（v0.108.0）

- 之前 `:app:lintDebug` 根本跑不起来：`Could not find androidx.compose.ui:ui-test-junit4:.`（androidTest 没有 Compose BOM 平台/版本）。
- 修 app/build.gradle.kts：`androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))`。
- 首次 lint：2 errors / 16 warnings（NewApi）：
  - `values/themes.xml` 的 `android:windowLightNavigationBar` 与 `android:windowLayoutInDisplayCutoutMode` 需要 API27，而 minSdk26；
  - 拆出 `values-v27/themes.xml` 完整 style 保留这两项；base `values/themes.xml` 只留 API26 可用项。
- 另外修 InlinedApi warning：UpdateController.verifyApk 的 flags 现在按 Build.VERSION.SDK_INT>=P 用 GET_SIGNING_CERTIFICATES，否则用 GET_SIGNATURES。
- 最终 `:app:testDebugUnitTest :app:assembleDebug :app:lintDebug` 全部 BUILD SUCCESSFUL；lint **0 errors / 15 warnings**（warning 主要是可升级依赖、Modifier 参数顺序、allowBackup dataExtractionRules、无 launcher icon）。
- 30 单测仍全过。
- 限制：未做 API26/27 实机/模拟器验证（仅按 lint 建议拆分资源）；15 warnings 未清；无 launcher icon 仍是 warning。
