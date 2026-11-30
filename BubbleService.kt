package com.studiox.app
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.*
import android.widget.TextView

class BubbleService : Service() {
    private var wm: WindowManager? = null
    private var v: TextView? = null
    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val p = WindowManager.LayoutParams(150, 150, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT)
        p.gravity = Gravity.TOP or Gravity.START; p.x = 20; p.y = 300
        val t = TextView(this)
        t.text = "X"; t.textSize = 20f; t.gravity = Gravity.CENTER; t.setTextColor(Color.BLACK)
        t.background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.parseColor("#D5DAE1")) }
        var sx = 0f; var sy = 0f; var ox = 0; var oy = 0; var moved = false
        t.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = e.rawX; sy = e.rawY; ox = p.x; oy = p.y; moved = false }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - sx).toInt(); val dy = (e.rawY - sy).toInt()
                    if (Math.abs(dx) + Math.abs(dy) > 12) moved = true
                    p.x = ox + dx; p.y = oy + dy; wm?.updateViewLayout(t, p)
                }
                MotionEvent.ACTION_UP -> if (!moved) startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
            }
            true
        }
        wm?.addView(t, p); v = t
    }

    override fun onDestroy() { v?.let { wm?.removeView(it) }; super.onDestroy() }
}
