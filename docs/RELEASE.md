# 一步一版本发布 & GitHub 在线一键升级

- 仓库（public）：<https://github.com/ctomall/dsh-web-native>
- 最新更新清单：<https://github.com/ctomall/dsh-web-native/releases/latest/download/update.json>
- 发布页：<https://github.com/ctomall/dsh-web-native/releases>
- 包名：`dev.dsh.webnative`（debug 为 `dev.dsh.webnative.debug`）
- 当前版本：见 `version.properties`

## 1. 一步一版本

**规则：每完成一个可验收的步骤 → versionCode +1 → versionName 升位 → 一个 tag → 一个 GitHub Release。**
同一个 versionCode 不重复发；失败用更高版本号重发；APK 签名始终保持同一张证书，否则无法覆盖安装。

| 版本 | versionCode | 步骤 |
| --- | --- | --- |
| v0.1.0 | 1 | 新建 Compose 工程 + 构建/安装/截图链路 |
| v0.2.0 | 2 | 聊天会话页静态 1:1 复刻（主题、图标、时间线、Composer） |
| v0.3.0 | 3 | 聊天页交互 v2（ChatUiState、输入、权限/模型菜单、复制、单测） |
| v0.4.0 | 4 | 一步一版本发布 + GitHub Release 应用内一键升级（本轮） |

版本事实源只有 `version.properties`：

```
VERSION_NAME=0.4.0
VERSION_CODE=4
```

`app/build.gradle.kts` 直接读取它写入 `defaultConfig.versionName/versionCode`，并注入：

- `BuildConfig.UPDATE_MANIFEST_URL`（默认 `.../releases/latest/download/update.json`，可用 `-PupdateManifestUrl=...` 覆盖做本地测试）
- `BuildConfig.RELEASES_URL`（默认仓库 Releases 页）

## 2. 发一个版本的步骤

```powershell
# 1) 下一个步骤：升版本（patch/minor/major 三选一）
node tools/bump-version.mjs minor

# 2) 在 CHANGELOG.md 顶部写一条 `## vX.Y.Z — 日期` 段落（make-release 会取这段当 release notes）

# 3) 本地验证（可选）
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug

# 4) 提交并打 tag（tag 必须等于 vVERSION_NAME；Actions 会校验）
git add -A
git commit -m "release: vX.Y.Z — 本步说明"
git tag vX.Y.Z
git push origin main
git push origin vX.Y.Z

# 5) 看 Actions，成功后会生成 GitHub Release：APK + update.json
gh run list --workflow release.yml --limit 3
gh release view vX.Y.Z
```

`.github/workflows/release.yml`（tag `v*` 触发）：

1. 校验 `GITHUB_REF_NAME == "v" + VERSION_NAME`
2. JDK 17 + Android 36 platform/build-tools
3. 解码 secret `DSH_WEB_KEYSTORE_BASE64` 到临时 `.p12`
4. `./gradlew :app:testDebugUnitTest :app:assembleRelease`
5. `node tools/make-release.mjs` → `dist/dsh-web-native-vX.Y.Z.apk`、`dist/update.json`、`dist/release-body.md`
6. `softprops/action-gh-release@v2` 发布（非 draft、非 prerelease → 会被 `/releases/latest` 选中）

需要的 GitHub Actions secrets（用 `gh secret set` 写入）：

| secret | 说明 |
| --- | --- |
| `DSH_WEB_KEYSTORE_BASE64` | `signing/release.p12` 的 base64（保留换行时用 `gh secret set ... < file.b64`） |
| `DSH_WEB_KEYSTORE_PASSWORD` | keystore 密码 |
| `DSH_WEB_KEY_ALIAS` | `dsh-web` |
| `DSH_WEB_KEY_PASSWORD` | key 密码 |

本地签名：`signing/keystore.properties`（被 `.gitignore` 排除）：
`KEYSTORE_PATH=signing/release.p12` / `KEYSTORE_PASSWORD=…` / `KEY_ALIAS=dsh-web` / `KEY_PASSWORD=…`。
`app/build.gradle.kts` 优先读环境变量 `DSH_WEB_KEYSTORE_PATH`、`DSH_WEB_KEYSTORE_PASSWORD`、`DSH_WEB_KEY_ALIAS`、`DSH_WEB_KEY_PASSWORD`，否则读该文件。
没有 key 时 `assembleRelease` 产出未签名包，`make-release.mjs` 会直接报错（不会误发）。

## 3. `update.json` 结构

```json
{
  "schema": 1,
  "versionName": "0.4.0",
  "versionCode": 4,
  "packageName": "dev.dsh.webnative",
  "apkAsset": "dsh-web-native-v0.4.0.apk",
  "apkUrl": "https://github.com/ctomall/dsh-web-native/releases/download/v0.4.0/dsh-web-native-v0.4.0.apk",
  "sha256": "…64 hex…",
  "sizeBytes": 1234567,
  "publishedAt": "…",
  "notes": "CHANGELOG 的 v0.4.0 段落",
  "htmlUrl": "https://github.com/ctomall/dsh-web-native/releases/tag/v0.4.0"
}
```

## 4. 应用内一键升级（UpdateController + UpdateDialog）

`DshWebNativeApp` 里 `remember { UpdateController(context) }`，启动 `LaunchedEffect(Unit) { check(silent=true) }`。

1. **静默检查**：HTTPS GET `releases/latest/download/update.json` → 校验 packageName 等于当前 `BuildConfig.APPLICATION_ID`、`versionCode > BuildConfig.VERSION_CODE`、`apkAsset` 安全文件名、https 地址、sha256 64hex、sizeBytes>0。
2. 有新版 → `UpdateUiState.Available(release)` → `UpdateDialog` 弹出「发现新版本 vX.Y.Z」，显示 CHANGELOG 摘要、版本、大小、「一键升级 / 稍后」。
3. 点 **一键升级** → `Downloading` 进度（LinearProgressIndicator + 百分比 + 已下载/总大小）→ 下载到 `cacheDir/updates/dsh-web-native-vX.Y.Z.apk.part`。
4. 校验：字节数 == sizeBytes；SHA-256 匹配；`PackageManager.getPackageArchiveInfo` 读到包名/版本号/签名摘要，必须与清单和当前已安装应用一致，且 versionCode 严格大于当前。
5. `canRequestPackageInstalls()` 为 true → `FileProvider.getUriForFile(..., "<applicationId>.fileprovider")` → `Intent.ACTION_VIEW` + MIME `application/vnd.android.package-archive` + `GRANT_READ_URI_PERMISSION` + ClipData → **Android 系统安装器**（用户确认后覆盖安装）。
6. 未允许安装未知应用 → 打开 `Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES`（package 限定）→ 返回应用点「继续安装」。
7. 状态：`Idle → Checking → Available → Downloading → (NeedsPermission →) Ready / Failed`。`Failed` 可以「重试」。
8. 安装器已打开后，对话框显示「再次打开安装器」「关闭」。

清单之外，安全依赖：GitHub HTTPS、SHA-256、包名、versionCode、签名证书摘要（与已安装 app 对比）多重校验；任何失败拒绝安装；没有静默安装（必须走系统安装器确认）。

### 限制 / 注意

- 只有启动时静默检查；手动「检查更新」入口尚未加入（后续可在设置/更多菜单接）。
- 仅稳定版 `latest` 一个通道；没有 beta。
- 模拟器/真机首次会要求允许“安装未知应用”；Android 系统安装器 UI 因 OEM 而异。
- 回滚：把有问题 Release 改为 prerelease/draft（让 latest 指回上一个），或发布更高 versionCode 的修复版。不能原地覆盖同 versionCode。
- `isNewerVersion` 是纯函数并有单测；完整网络/安装链路在模拟器上用本地测试清单 + 本地 APK 验证（见 PROGRESS）。

## 5. 本轮验证（最终结果以 PROGRESS 为准）

- 本地 `assembleRelease`（签名）→ `make-release.mjs` → GitHub Release v0.4.0。
- 从 `https://github.com/ctomall/dsh-web-native/releases/latest/download/update.json` 可读到 v0.4.0。
- 模拟器安装旧版本后，启动检查到新版本显示弹窗，点击“一键升级”走完下载校验并打开系统安装器。
