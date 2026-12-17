package com.example.amoledspot

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager

class SpotService : Service() {
    private lateinit var windowManager: WindowManager
    private var spotView: View? = null
    private val channelId = "amoled_spot"

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(7, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_SHOW) showSpot()
        return START_STICKY
    }

    private fun showSpot() {
        if (spotView != null) return

        val density = resources.displayMetrics.density
        // 140 dp is approximately 2.2 cm on a typical phone-density display.
        val diameter = (140 * density).toInt()

        val view = object : View(this) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                style = Paint.Style.FILL
            }

            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val d = diameter.toFloat()
                val path = Path().apply {
                    // Almost circular, with only very subtle edge irregularity.
                    moveTo(d * 0.50f, d * 0.015f)
                    cubicTo(d * 0.77f, d * 0.005f, d * 0.985f, d * 0.22f, d * 0.99f, d * 0.49f)
                    cubicTo(d * 1.00f, d * 0.75f, d * 0.77f, d * 0.985f, d * 0.51f, d * 0.99f)
                    cubicTo(d * 0.24f, d * 1.00f, d * 0.015f, d * 0.78f, d * 0.01f, d * 0.51f)
                    cubicTo(d * 0.005f, d * 0.24f, d * 0.23f, d * 0.015f, d * 0.50f, d * 0.015f)
                    close()
                }
                canvas.drawPath(path, paint)
            }
        }

        val params = WindowManager.LayoutParams(
            diameter,
            diameter,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            android.graphics.PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.START
            x = (8 * density).toInt()
            y = (18 * density).toInt()
        }

        windowManager.addView(view, params)
        spotView = view
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "AMOLED Spot", NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
                .setContentTitle("AMOLED Spot работает")
                .setContentText("Чёрное пятно отображается поверх экрана")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setOngoing(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("AMOLED Spot работает")
                .setContentText("Чёрное пятно отображается поверх экрана")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setOngoing(true)
                .build()
        }
    }

    override fun onDestroy() {
        spotView?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        spotView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_SHOW = "com.example.amoledspot.SHOW"
    }
}
