package com.wearphones.app.media

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import android.service.notification.NotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LiveMediaInfo(
    val title: String = "Tidak ada media aktif",
    val artist: String = "Buka Spotify / YouTube Music lalu izinkan akses",
    val isPlaying: Boolean = false,
    val hasAccess: Boolean = false
)

object LiveMediaState {
    private val _info = MutableStateFlow(LiveMediaInfo())
    val info: StateFlow<LiveMediaInfo> = _info.asStateFlow()

    fun update(info: LiveMediaInfo) {
        _info.value = info
    }

    fun isNotificationAccessEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return enabled.contains(context.packageName)
    }

    fun refreshFromSystem(context: Context) {
        val hasAccess = isNotificationAccessEnabled(context)
        if (!hasAccess) {
            _info.value = LiveMediaInfo(hasAccess = false)
            return
        }
        try {
            val mgr = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val comp = ComponentName(context, WearPhonesNotificationListener::class.java)
            val controllers: List<MediaController> = mgr.getActiveSessions(comp)
            val active = controllers.firstOrNull {
                it.playbackState?.state == PlaybackState.STATE_PLAYING
            } ?: controllers.firstOrNull()

            if (active != null) {
                val meta = active.metadata
                val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Media sedang aktif"
                val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                    ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                    ?: active.packageName
                val playing = active.playbackState?.state == PlaybackState.STATE_PLAYING
                _info.value = LiveMediaInfo(
                    title = title,
                    artist = artist,
                    isPlaying = playing,
                    hasAccess = true
                )
            } else {
                _info.value = LiveMediaInfo(
                    title = "Siap memutar",
                    artist = "Putar lagu di aplikasi musik HP kamu",
                    isPlaying = false,
                    hasAccess = true
                )
            }
        } catch (_: Exception) {
            _info.value = LiveMediaInfo(hasAccess = hasAccess)
        }
    }
}

class WearPhonesNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        LiveMediaState.refreshFromSystem(this)
    }

    override fun onNotificationPosted(sbn: android.service.notification.StatusBarNotification?) {
        LiveMediaState.refreshFromSystem(this)
    }
}
