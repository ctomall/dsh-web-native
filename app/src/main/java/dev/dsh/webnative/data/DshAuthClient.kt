package dev.dsh.webnative.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Exchanges the `dsh web` entry URL (`/?token=<launchToken>`) for the
 * HttpOnly `dsh-auth-*` session cookie.
 *
 * The DSH token auth handler answers a valid GET with a 303 to `./` and a
 * single `Set-Cookie: dsh-auth-...`; this performs the exchange natively, no
 * WebView required. See dsh-host-authentication-token/src/browser-auth.ts
 * (`authorizeIndex` → `exchange`).
 */
class DshAuthClient {

    suspend fun exchangeEntryUrl(entryUrl: String): DshConnection = withContext(Dispatchers.IO) {
        val url = URL(entryUrl.trim())
        val query = url.query.orEmpty()
        if (!query.split('&').any { it.substringBefore('=') == "token" }) {
            throw IOException("入口链接里没有 token 参数")
        }
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = false
            connectTimeout = 8_000
            readTimeout = 15_000
            setRequestProperty("Accept", "text/html")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..399) {
                throw IOException("登录请求失败：HTTP $code")
            }
            val cookies = conn.headerFields.entries
                .filter { it.key?.equals("Set-Cookie", ignoreCase = true) == true }
                .flatMap { it.value }
            val cookie = cookies
                .firstOrNull { it.trimStart().startsWith("dsh-auth-") }
                ?.substringBefore(';')
                ?.trim()
                ?: throw IOException("DSH 没有返回 dsh-auth cookie（检查 token 是否已失效）")
            DshConnection(baseUrl = "${url.protocol}://${url.authority}", cookie = cookie)
        } finally {
            conn.disconnect()
        }
    }
}
