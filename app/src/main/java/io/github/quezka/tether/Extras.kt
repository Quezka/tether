package io.github.quezka.tether

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Handler
import android.os.Looper
import org.json.JSONObject

/** Find my phone: loud alarm sound until stopped (phone, computer, or 60 s). */
object Ringer {
    private var player: MediaPlayer? = null
    private var volumeBefore = -1
    private val main = Handler(Looper.getMainLooper())
    private const val ID = 41

    fun start(context: Context) {
        stop(context)
        val audio = context.getSystemService(AudioManager::class.java)
        volumeBefore = audio.getStreamVolume(AudioManager.STREAM_ALARM)
        audio.setStreamVolume(AudioManager.STREAM_ALARM, audio.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        player = runCatching {
            MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                setDataSource(context, uri)
                isLooping = true
                prepare()
                start()
            }
        }.getOrNull()
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("ring", context.getString(R.string.channel_ring), NotificationManager.IMPORTANCE_HIGH)
            .apply { setSound(null, null) })
        val stop = PendingIntent.getBroadcast(context, ID, Intent(context, StopRinging::class.java), PendingIntent.FLAG_IMMUTABLE)
        nm.notify(ID, Notification.Builder(context, "ring").setSmallIcon(R.drawable.ic_status)
            .setContentTitle(context.getString(R.string.ringing_title)).setContentText(context.getString(R.string.ringing_text))
            .setContentIntent(stop).setDeleteIntent(stop).setCategory(Notification.CATEGORY_ALARM)
            .addAction(Notification.Action.Builder(null, context.getString(R.string.ringing_stop), stop).build()).build())
        main.postDelayed({ stop(context) }, 60_000)
    }

    fun stop(context: Context) {
        main.removeCallbacksAndMessages(null)
        player?.let { runCatching { it.stop(); it.release() } }
        if (player != null && volumeBefore >= 0) {
            context.getSystemService(AudioManager::class.java).setStreamVolume(AudioManager.STREAM_ALARM, volumeBefore, 0)
        }
        player = null
        context.getSystemService(NotificationManager::class.java).cancel(ID)
    }
}

class StopRinging : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = Ringer.stop(context)
}

/** A link sent from the computer: a notification to tap (android blocks opening it from the background). */
object Links {
    fun show(context: Context, url: String) {
        val uri = runCatching { Uri.parse(url.trim()) }.getOrNull() ?: return
        if (uri.scheme !in setOf("http", "https")) return // only web pages <- no intents from the network
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("links", context.getString(R.string.channel_links), NotificationManager.IMPORTANCE_HIGH))
        val open = PendingIntent.getActivity(context, url.hashCode(), Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE)
        nm.notify(url.hashCode(), Notification.Builder(context, "links").setSmallIcon(R.drawable.ic_status)
            .setContentTitle(context.getString(R.string.link_title)).setContentText(url).setContentIntent(open).setAutoCancel(true).build())
    }
}

/** What's playing on the phone, sent to the computer; play/pause/next/previous from there. */
object Media {
    private var controllers: List<MediaController> = emptyList()
    private val callback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) = report()
        override fun onPlaybackStateChanged(state: PlaybackState?) = report()
    }

    fun watch(listener: NotifWatcher) {
        val sessions = listener.getSystemService(MediaSessionManager::class.java)
        val component = ComponentName(listener, NotifWatcher::class.java)
        runCatching {
            update(sessions.getActiveSessions(component))
            sessions.addOnActiveSessionsChangedListener({ update(it.orEmpty()) }, component)
        }
    }

    private fun update(list: List<MediaController>) {
        controllers.forEach { runCatching { it.unregisterCallback(callback) } }
        controllers = list
        controllers.forEach { runCatching { it.registerCallback(callback, Handler(Looper.getMainLooper())) } }
        report()
    }

    private fun current(): MediaController? =
        controllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING } ?: controllers.firstOrNull()

    fun report() {
        val c = current()
        val m = c?.metadata
        val msg = JSONObject().put("t", "media")
        if (c != null && m != null) {
            msg.put("app", c.packageName).put("title", m.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty())
                .put("artist", m.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: m.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST).orEmpty())
                .put("playing", c.playbackState?.state == PlaybackState.STATE_PLAYING)
        }
        LinkService.send(msg)
    }

    fun command(cmd: String) {
        val t = current()?.transportControls ?: return
        when (cmd) {
            "play_pause" -> if (current()?.playbackState?.state == PlaybackState.STATE_PLAYING) t.pause() else t.play()
            "next" -> t.skipToNext()
            "previous" -> t.skipToPrevious()
        }
    }
}
