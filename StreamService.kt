package com.studiox.app
import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import com.pedro.common.ConnectChecker
import com.pedro.library.rtmp.RtmpDisplay

object Status { var cb: ((String) -> Unit)? = null }

class StreamService : Service(), ConnectChecker {
    private var disp: RtmpDisplay? = null
    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, f: Int, s: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("sx", "Streaming", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "sx").setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("Studio X is live").build()
        startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
        val url = i?.getStringExtra("url") ?: return START_NOT_STICKY
        val data = i.getParcelableExtra<Intent>("data")
        val d = RtmpDisplay(this, true, this)
        d.setIntentResult(i.getIntExtra("code", 0), data)
        val dpi = resources.displayMetrics.densityDpi
        if (d.prepareVideo(1280, 720, 30, 4000 * 1024, 0, dpi) && d.prepareAudio(128 * 1024, 44100, true)) d.startStream(url)
        disp = d
        return START_NOT_STICKY
    }

    override fun onDestroy() { disp?.stopStream(); disp = null; super.onDestroy() }

    override fun onConnectionStarted(url: String) {}
    override fun onConnectionSuccess() { Status.cb?.invoke("ok") }
    override fun onConnectionFailed(reason: String) { Status.cb?.invoke("fail:" + reason) }
    override fun onNewBitrate(bitrate: Long) {}
    override fun onDisconnect() { Status.cb?.invoke("off") }
    override fun onAuthError() { Status.cb?.invoke("fail:wrong stream key or login") }
    override fun onAuthSuccess() {}
}
