package dev.dsh.webnative.data

import android.content.Context

data class DshConnection(
    val baseUrl: String,
    val cookie: String,
)

/**
 * Local connection settings. The DSH web host authenticates the browser with
 * an HttpOnly `dsh-auth-*` cookie after following its tokenised entry URL.
 * For now the debug app can seed these values from intent extras; a proper
 * "connect DSH" login screen will replace that later.
 */
object DshConnectionStore {
    private const val PREFS = "dsh_connection"
    private const val KEY_BASE_URL = "base_url"
    private const val KEY_COOKIE = "cookie"

    fun load(context: Context): DshConnection? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val base = prefs.getString(KEY_BASE_URL, null)?.takeIf { it.isNotBlank() } ?: return null
        val cookie = prefs.getString(KEY_COOKIE, null)?.takeIf { it.isNotBlank() } ?: return null
        return DshConnection(baseUrl = base.trimEnd('/'), cookie = cookie)
    }

    fun save(context: Context, baseUrl: String, cookie: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_BASE_URL, baseUrl.trim().trimEnd('/'))
            .putString(KEY_COOKIE, cookie.trim())
            .apply()
    }
}
