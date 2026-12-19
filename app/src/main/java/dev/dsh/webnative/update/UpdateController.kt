package dev.dsh.webnative.update

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import dev.dsh.webnative.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

/** A published release that the app can download and install. */
data class UpdateRelease(
    val versionName: String,
    val versionCode: Int,
    val packageName: String,
    val apkAsset: String,
    val apkUrl: String,
    val sha256: String,
    val sizeBytes: Long,
    val publishedAt: String,
    val notes: String,
    val htmlUrl: String,
)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data object UpToDate : UpdateUiState
    data class Available(val release: UpdateRelease) : UpdateUiState
    data class Downloading(val release: UpdateRelease, val downloaded: Long, val total: Long) : UpdateUiState
    data class NeedsPermission(val release: UpdateRelease, val apk: File) : UpdateUiState
    data class Ready(val release: UpdateRelease, val apk: File) : UpdateUiState
    data class Failed(val message: String, val release: UpdateRelease? = null) : UpdateUiState
}

/** Used by both the app and unit tests: a strictly greater versionCode is an update. */
fun isNewerVersion(remoteVersionCode: Int, localVersionCode: Int): Boolean =
    remoteVersionCode > localVersionCode

/**
 * GitHub Releases OTA for "一步一版本发布，在线一键升级".
 *
 * The app reads the latest release's `update.json` (stable URL under
 * releases/latest/download), verifies the package/version/sha256/signature,
 * downloads the APK into cache and opens Android's package installer.
 */
class UpdateController(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null
    private var downloadedApk: File? = null

    var state: UpdateUiState by mutableStateOf(UpdateUiState.Idle)
        private set

    /** Silent checks never surface network errors (startup). Manual checks do. */
    fun check(silent: Boolean = true) {
        if (job?.isActive == true) return
        state = UpdateUiState.Checking
        job = scope.launch {
            try {
                val release = withContext(Dispatchers.IO) { fetchLatestRelease() }
                state = when {
                    isNewerVersion(release.versionCode, BuildConfig.VERSION_CODE) -> UpdateUiState.Available(release)
                    silent -> UpdateUiState.Idle
                    else -> UpdateUiState.UpToDate
                }
            } catch (e: Exception) {
                state = if (silent) UpdateUiState.Idle else UpdateUiState.Failed(e.message ?: "检查更新失败")
            }
        }
    }

    /** One tap on "一键升级": download → verify → open the system package installer. */
    fun upgrade(release: UpdateRelease) {
        if (job?.isActive == true) return
        state = UpdateUiState.Downloading(release, 0L, release.sizeBytes)
        job = scope.launch {
            try {
                val apk = withContext(Dispatchers.IO) { downloadAndVerify(release) }
                downloadedApk = apk
                if (canInstallPackages()) {
                    launchInstaller(apk)
                    state = UpdateUiState.Ready(release, apk)
                } else {
                    openInstallPermissionSettings()
                    state = UpdateUiState.NeedsPermission(release, apk)
                }
            } catch (e: Exception) {
                state = UpdateUiState.Failed(e.message ?: "升级失败", release)
            }
        }
    }

    /** Called from the "再次打开安装器" / "继续安装" buttons after the user returns from settings. */
    fun retryInstall() {
        val apk = downloadedApk ?: return
        val release = when (val current = state) {
            is UpdateUiState.Ready -> current.release
            is UpdateUiState.NeedsPermission -> current.release
            else -> return
        }
        if (canInstallPackages()) {
            launchInstaller(apk)
            state = UpdateUiState.Ready(release, apk)
        } else {
            openInstallPermissionSettings()
            state = UpdateUiState.NeedsPermission(release, apk)
        }
    }

    fun dismiss() {
        if (state !is UpdateUiState.Downloading) state = UpdateUiState.Idle
    }

    private fun canInstallPackages(): Boolean = appContext.packageManager.canRequestPackageInstalls()

    private fun openInstallPermissionSettings() {
        try {
            appContext.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                    data = Uri.parse("package:${appContext.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
        } catch (_: Exception) {
            try {
                appContext.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
            }
        }
    }

    private fun launchInstaller(apk: File) {
        val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = ClipData.newRawUri("DSH Web Native update", uri)
        }
        appContext.startActivity(intent)
    }

    // ---- network -------------------------------------------------------------------------------

    private fun fetchLatestRelease(): UpdateRelease {
        val obj = JSONObject(httpGetText(BuildConfig.UPDATE_MANIFEST_URL))
        val versionName = obj.optString("versionName").trim()
        val versionCode = obj.optInt("versionCode", 0)
        val packageName = obj.optString("packageName").trim()
        val apkAsset = obj.optString("apkAsset").trim()
        val apkUrl = obj.optString("apkUrl").trim()
        val sha256 = obj.optString("sha256").trim().lowercase(Locale.ROOT)
        val sizeBytes = obj.optLong("sizeBytes", 0L)

        if (packageName != BuildConfig.APPLICATION_ID) throw IOException("更新清单的包名与当前应用不一致")
        if (versionCode <= 0 || versionName.isEmpty()) throw IOException("更新清单缺少有效版本信息")
        if (!apkAsset.endsWith(".apk") || apkAsset.contains('/') || apkAsset.contains('\\')) {
            throw IOException("更新清单的 APK 文件名无效")
        }
        if (!isAllowedUpdateUrl(apkUrl)) throw IOException("更新地址必须使用 HTTPS")
        if (!Regex("[0-9a-f]{64}").matches(sha256)) throw IOException("更新清单缺少有效的 SHA-256")
        if (sizeBytes <= 0) throw IOException("更新清单缺少文件大小")

        return UpdateRelease(
            versionName = versionName,
            versionCode = versionCode,
            packageName = packageName,
            apkAsset = apkAsset,
            apkUrl = apkUrl,
            sha256 = sha256,
            sizeBytes = sizeBytes,
            publishedAt = obj.optString("publishedAt"),
            notes = obj.optString("notes"),
            htmlUrl = obj.optString("htmlUrl"),
        )
    }

    private fun isAllowedUpdateUrl(url: String): Boolean =
        url.startsWith("https://") || (BuildConfig.DEBUG && url.startsWith("http://"))

    private fun fetchLatestReleaseSafe(): UpdateRelease = fetchLatestRelease()

    private fun httpGetText(url: String): String {
        if (!isAllowedUpdateUrl(url)) throw IOException("更新地址必须使用 HTTPS")
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 20_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "DSH-Web-Native/${BuildConfig.VERSION_NAME} (Android)")
                setRequestProperty("Accept", "application/json, application/octet-stream")
            }
            val code = conn.responseCode
            if (code !in 200..299) throw IOException("获取更新失败（HTTP $code）")
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn?.disconnect()
        }
    }

    private fun downloadAndVerify(release: UpdateRelease): File {
        val dir = File(appContext.cacheDir, "updates")
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("无法创建更新缓存目录")
        val target = File(dir, release.apkAsset)
        val part = File(dir, release.apkAsset + ".part")
        if (part.exists() && !part.delete()) throw IOException("无法清理旧的临时文件")

        var conn: HttpURLConnection? = null
        try {
            conn = (URL(release.apkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "DSH-Web-Native/${BuildConfig.VERSION_NAME} (Android)")
                setRequestProperty("Accept", "application/octet-stream")
            }
            val code = conn.responseCode
            if (code !in 200..299) throw IOException("下载安装包失败（HTTP $code）")
            val total = if (release.sizeBytes > 0) release.sizeBytes else conn.contentLengthLong.coerceAtLeast(0L)
            val digest = MessageDigest.getInstance("SHA-256")
            var bytes = 0L
            var lastEmit = 0L
            conn.inputStream.use { input ->
                FileOutputStream(part).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buffer)
                        if (n <= 0) break
                        output.write(buffer, 0, n)
                        digest.update(buffer, 0, n)
                        bytes += n
                        val now = System.currentTimeMillis()
                        if (now - lastEmit > 140L) {
                            lastEmit = now
                            val done = bytes
                            scope.launch {
                                val current = state
                                if (current is UpdateUiState.Downloading) {
                                    state = current.copy(downloaded = done, total = total)
                                }
                            }
                        }
                    }
                }
            }
            if (bytes != release.sizeBytes) throw IOException("安装包大小与更新清单不一致")
            val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
            if (!actualSha.equals(release.sha256, ignoreCase = true)) {
                throw SecurityException("SHA-256 校验失败，已拒绝安装")
            }
            verifyApk(part, release)
            if (target.exists() && !target.delete()) throw IOException("无法替换旧的更新包")
            if (!part.renameTo(target)) throw IOException("无法保存下载的安装包")
            return target
        } catch (e: Exception) {
            if (part.exists()) part.delete()
            throw e
        } finally {
            conn?.disconnect()
        }
    }

    private fun verifyApk(apk: File, release: UpdateRelease) {
        val pm = appContext.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION") PackageManager.GET_SIGNATURES
        }
        val archive = pm.getPackageArchiveInfo(apk.absolutePath, flags) ?: throw SecurityException("无法读取安装包信息")
        if (archive.packageName != appContext.packageName) throw SecurityException("安装包包名与当前应用不一致")
        val archiveCode = versionCodeOf(archive)
        if (archiveCode != release.versionCode) throw SecurityException("安装包版本号与更新清单不一致")
        if (!isNewerVersion(archiveCode, BuildConfig.VERSION_CODE)) throw SecurityException("安装包版本并不高于当前版本")
        val archiveSigners = signerDigests(archive)
        val ownSigners = signerDigests(pm.getPackageInfo(appContext.packageName, flags))
        if (archiveSigners.isEmpty() || archiveSigners != ownSigners) {
            throw SecurityException("安装包签名与当前应用不一致，已拒绝安装")
        }
    }

    private fun versionCodeOf(info: PackageInfo): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode.toInt() else @Suppress("DEPRECATION") info.versionCode

    private fun signerDigests(info: PackageInfo): List<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION") info.signatures
        } ?: return emptyList()
        val md = MessageDigest.getInstance("SHA-256")
        return signatures.map { md.digest(it.toByteArray()).joinToString("") { b -> "%02x".format(b) } }.sorted()
    }
}
