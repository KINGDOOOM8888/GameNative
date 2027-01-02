package app.gamenative.api

import app.gamenative.utils.Net
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONObject
import timber.log.Timber

data class RemoteAnnouncement(
    val id: String,
    val title: String,
    val content: String,
    val buttonText: String?,
    val buttonUrl: String?,
    val dismissText: String,
    val showOnce: Boolean,
)

/**
 * Fetches the public announcement document independently of the app's authenticated APIs.
 * The JSON file can be edited in the launcher repository without publishing a new APK.
 */
object RemoteAnnouncementService {
    private const val CONFIG_URL =
        "https://raw.githubusercontent.com/KINGDOOOM8888/GameNative/v1.4.3-laoda-custom/remote-announcement.json"
    private const val MAX_CONFIG_CHARS = 32 * 1024

    suspend fun fetch(): RemoteAnnouncement? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$CONFIG_URL?t=${System.currentTimeMillis()}")
            .get()
            .header("Cache-Control", "no-cache")
            .build()

        try {
            Net.http.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Timber.w("Remote announcement request failed: HTTP ${response.code}")
                    return@withContext null
                }

                val raw = response.body?.string()?.takeIf { it.length <= MAX_CONFIG_CHARS }
                    ?: return@withContext null
                val json = JSONObject(raw)
                if (!json.optBoolean("enabled", false)) return@withContext null

                val id = json.optString("id").trim().take(128)
                val title = json.optString("title").trim().take(120)
                val content = json.optString("content").trim().take(16 * 1024)
                if (id.isBlank() || title.isBlank() || content.isBlank()) return@withContext null

                // Only open HTTPS links supplied by the remote announcement document.
                val buttonUrl = json.optString("buttonUrl")
                    .trim()
                    .takeIf { it.isNotBlank() }
                    ?.let { it.toHttpUrlOrNull()?.takeIf { url -> url.isHttps }?.toString() }
                val buttonText = json.optString("buttonText", "查看详情")
                    .trim()
                    .take(32)
                    .takeIf { buttonUrl != null && it.isNotBlank() }

                RemoteAnnouncement(
                    id = id,
                    title = title,
                    content = content,
                    buttonText = buttonText,
                    buttonUrl = buttonUrl,
                    dismissText = json.optString("dismissText", "关闭")
                        .trim()
                        .take(16)
                        .ifBlank { "关闭" },
                    showOnce = json.optBoolean("showOnce", true),
                )
            }
        } catch (error: Exception) {
            Timber.w(error, "Unable to load remote announcement")
            null
        }
    }
}
