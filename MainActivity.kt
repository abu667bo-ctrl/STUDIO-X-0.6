package com.studiox.app
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.webkit.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {
    private lateinit var web: WebView
    private var pending = ""

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        web = WebView(this); setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(r: PermissionRequest) { r.grant(r.resources) }
        }
        web.addJavascriptInterface(Bridge(), "Android")
        Status.cb = { s -> runOnUiThread { web.evaluateJavascript("window.nativeStatus&&window.nativeStatus('" + s.replace("'", "") + "')", null) } }
        web.loadUrl("file:///android_asset/index.html")
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA, Manifest.permission.POST_NOTIFICATIONS), 1)
    }

    inner class Bridge {
        @JavascriptInterface fun start(url: String): Boolean {
            pending = url
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                runOnUiThread { ActivityCompat.requestPermissions(this@MainActivity, arrayOf(Manifest.permission.RECORD_AUDIO), 1) }
                return false
            }
            if (!Settings.canDrawOverlays(this@MainActivity)) {
                runOnUiThread { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) }
                return false
            }
            runOnUiThread {
                val mp = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                startActivityForResult(mp.createScreenCaptureIntent(), 7)
            }
            return true
        }
        @JavascriptInterface fun stop() {
            stopService(Intent(this@MainActivity, StreamService::class.java))
            stopService(Intent(this@MainActivity, BubbleService::class.java))
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(rq: Int, rs: Int, d: Intent?) {
        super.onActivityResult(rq, rs, d)
        if (rq == 7 && rs == Activity.RESULT_OK && d != null) {
            val i = Intent(this, StreamService::class.java).putExtra("url", pending).putExtra("code", rs).putExtra("data", d)
            startForegroundService(i)
            startService(Intent(this, BubbleService::class.java))
            moveTaskToBack(true)
        }
    }
}
