package app.gamenative.ui.component.dialog

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import app.gamenative.api.RemoteAnnouncementService

/**
 * Loads the remotely managed notice once per app process and displays it with the
 * launcher's existing themed dialog. Change the announcement id to publish a new notice.
 */
@Composable
fun RemoteAnnouncementHost() {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var announcement by remember { mutableStateOf<app.gamenative.api.RemoteAnnouncement?>(null) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val remote = RemoteAnnouncementService.fetch() ?: return@LaunchedEffect
        val preferences = context.getSharedPreferences("remote_announcement", Context.MODE_PRIVATE)
        val lastShownId = preferences.getString("last_shown_id", null)
        if (remote.showOnce && lastShownId == remote.id) return@LaunchedEffect

        announcement = remote
        visible = true
        if (remote.showOnce) {
            preferences.edit().putString("last_shown_id", remote.id).apply()
        }
    }

    val current = announcement
    if (visible && current != null) {
        MessageDialog(
            visible = true,
            title = current.title,
            message = current.content,
            dismissBtnText = current.dismissText,
            onDismissRequest = { visible = false },
            onDismissClick = { visible = false },
            actionBtnText = current.buttonText,
            onActionClick = if (current.buttonUrl != null) {
                {
                    visible = false
                    runCatching { uriHandler.openUri(current.buttonUrl) }
                }
            } else {
                null
            },
        )
    }
}
