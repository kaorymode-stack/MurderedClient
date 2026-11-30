
package com.murdered.client

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private val handler = Handler(Looper.getMainLooper())

    private var overlay: View? = null
    private var minecraftSeen = false
    private var missingSince = 0L
    private var startedAt = 0L

    private val minecraftPackage = "com.mojang.minecraftpe"

    private val monitor = object : Runnable {
        override fun run() {
            val now = System.currentTimeMillis()
            val active = isMinecraftForeground()

            if (active) {
                minecraftSeen = true
                missingSince = 0L
                showOverlay()
            } else {
                hideOverlay()

                if (minecraftSeen) {
                    if (missingSince == 0L) {
                        missingSince = now
                    }

                    // Minecraft закрыт — останавливаем оверлей.
                    if (now - missingSince >= 1200L) {
                        stopSelf()
                        return
                    }
                } else if (now - startedAt > 120000L) {
                    // Игра так и не открылась.
                    stopSelf()
                    return
                }
            }

            handler.postDelayed(this, 400L)
        }
    }

    override fun onCreate() {
        super.onCreate()

        windowManager =
            getSystemService(Context.WINDOW_SERVICE) as WindowManager

        startedAt = System.currentTimeMillis()

        createNotificationChannel()
        startForeground(71, createNotification())

        handler.post(monitor)
    }

    override fun onStartCommand(
        intent: android.content.Intent?,
        flags: Int,
        startId: Int
    ): Int {
        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "murdered_overlay",
                "MURDERED Overlay",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager =
                getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, "murdered_overlay")
                .setContentTitle("MURDERED Overlay")
                .setContentText("Оверлей ожидает запуск Minecraft")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setOngoing(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("MURDERED Overlay")
                .setContentText("Оверлей ожидает запуск Minecraft")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setOngoing(true)
                .build()
        }
    }

    private fun isMinecraftForeground(): Boolean {
        val usageManager =
            getSystemService(Context.USAGE_STATS_SERVICE)
                    as UsageStatsManager

        val end = System.currentTimeMillis()
        val begin = end - 10000L

        val events = usageManager.queryEvents(begin, end)
        val event = UsageEvents.Event()

        var foregroundPackage = ""

        while (events.hasNextEvent()) {
            events.getNextEvent(event)

            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED,
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    foregroundPackage = event.packageName
                }

                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                    if (foregroundPackage == event.packageName) {
                        foregroundPackage = ""
                    }
                }
            }
        }

        return foregroundPackage == minecraftPackage
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun createOverlay(): View {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(15), dp(7), dp(15), dp(7))

            background = GradientDrawable().apply {
                setColor(Color.argb(205, 8, 8, 12))
                cornerRadius = dp(25).toFloat()
                setStroke(
                    dp(1),
                    Color.argb(65, 160, 160, 175)
                )
            }
        }

        fun addText(
            value: String,
            color: Int,
            bold: Boolean = false
        ) {
            val text = TextView(this).apply {
                this.text = value
                setTextColor(color)
                textSize = 13f
                typeface = if (bold) {
                    Typeface.DEFAULT_BOLD
                } else {
                    Typeface.DEFAULT
                }
                gravity = Gravity.CENTER
                includeFontPadding = false
            }

            container.addView(
                text,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }

        val gap = dp(9)

        fun addGap() {
            container.addView(
                View(this),
                LinearLayout.LayoutParams(gap, 1)
            )
        }

        addText(
            "murdered.cc",
            Color.rgb(23, 43, 112),
            true
        )

        addGap()
        addText("|", Color.GRAY)
        addGap()

        addText("-- ms", Color.WHITE)

        addGap()
        addText("|", Color.GRAY)
        addGap()

        addText("-- FPS", Color.WHITE)

        return container
    }

    private fun showOverlay() {
        if (overlay != null) return

        val view = createOverlay()

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            dp(38),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            android.graphics.PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(8)
        }

        try {
            windowManager.addView(view, params)
            overlay = view
        } catch (_: Exception) {
            overlay = null
        }
    }

    private fun hideOverlay() {
        val view = overlay ?: return

        try {
            windowManager.removeView(view)
        } catch (_: Exception) {
        }

        overlay = null
    }

    override fun onDestroy() {
        handler.removeCallbacks(monitor)
        hideOverlay()
        super.onDestroy()
    }

    override fun onBind(intent: android.content.Intent?): IBinder? {
        return null
    }
}
