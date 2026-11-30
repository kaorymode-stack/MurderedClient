
package com.murdered.client

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.*
import android.net.Uri
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.animation.ValueAnimator
import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.view.animation.DecelerateInterpolator
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var launcher: LauncherView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        window.navigationBarColor = Color.BLACK
        window.statusBarColor = Color.BLACK

        launcher = LauncherView()
        setContentView(launcher)
    }

    inner class LauncherView : View(this@MainActivity) {

        private val p = Paint(Paint.ANTI_ALIAS_FLAG)

        private var progress = 0f
        private var loading = false
        private var launching = false

        private var launchRect = RectF()
        private var telegramRect = RectF()

        private val density = resources.displayMetrics.density

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val save = canvas.save()
            canvas.scale(density, density)

            val w = width / density
            val h = height / density

            drawBackground(canvas, w, h)

            if (loading) {
                drawProgress(canvas, w, h)
            } else {
                drawLaunch(canvas, w, h)
            }

            drawTelegram(canvas, w, h)

            canvas.restoreToCount(save)
        }

        private fun drawBackground(c: Canvas, w: Float, h: Float) {
            c.drawColor(Color.rgb(9, 9, 10))

            val clouds = listOf(
                Triple(w * .10f, h * .12f, w * .38f),
                Triple(w * .87f, h * .24f, w * .34f),
                Triple(w * .13f, h * .77f, w * .40f),
                Triple(w * .87f, h * .80f, w * .35f)
            )

            for ((x, y, r) in clouds) {
                p.shader = RadialGradient(
                    x, y, r,
                    intArrayOf(
                        Color.argb(55, 115, 115, 120),
                        Color.argb(22, 70, 70, 75),
                        Color.TRANSPARENT
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )

                c.drawRect(0f, 0f, w, h, p)
            }

            p.shader = null

            p.style = Paint.Style.STROKE
            p.strokeWidth = 1.2f
            p.color = Color.argb(32, 210, 210, 215)

            val wave = Path().apply {
                moveTo(-20f, h * .55f)
                cubicTo(
                    w * .20f, h * .34f,
                    w * .35f, h * .64f,
                    w * .53f, h * .44f
                )
                cubicTo(
                    w * .72f, h * .24f,
                    w * .83f, h * .62f,
                    w + 20f, h * .38f
                )
            }

            c.drawPath(wave, p)

            p.style = Paint.Style.FILL
        }

        private fun drawLaunch(c: Canvas, w: Float, h: Float) {
            val cx = w / 2f
            val cy = h * .53f

            launchRect = RectF(
                cx - 175f,
                cy - 35f,
                cx + 175f,
                cy + 35f
            )

            p.shader = null
            p.clearShadowLayer()
            p.style = Paint.Style.FILL
            p.color = Color.WHITE

            c.drawRoundRect(
                launchRect,
                45f,
                45f,
                p
            )

            p.color = Color.rgb(18, 18, 18)
            p.textSize = 24f
            p.textAlign = Paint.Align.CENTER
            p.typeface = Typeface.DEFAULT_BOLD

            c.drawText(
                "L A U N C H",
                cx,
                cy + 8f,
                p
            )
        }

        private fun drawProgress(c: Canvas, w: Float, h: Float) {
            val cx = w / 2f
            val cy = h * .53f

            val bar = RectF(
                cx - 175f,
                cy - 6f,
                cx + 175f,
                cy + 6f
            )

            p.shader = null
            p.clearShadowLayer()
            p.style = Paint.Style.FILL

            p.color = Color.rgb(48, 48, 50)
            c.drawRoundRect(bar, 20f, 20f, p)

            val fillWidth = bar.width() * progress / 100f

            if (fillWidth > 0f) {
                val fill = RectF(
                    bar.left,
                    bar.top,
                    bar.left + fillWidth,
                    bar.bottom
                )

                p.color = Color.WHITE
                c.drawRoundRect(fill, 20f, 20f, p)
            }

            p.textAlign = Paint.Align.CENTER
            p.textSize = 22f
            p.typeface = Typeface.DEFAULT_BOLD
            p.color = Color.WHITE

            c.drawText(
                "${progress.toInt()}%",
                cx,
                cy + 48f,
                p
            )
        }

        private fun drawTelegram(c: Canvas, w: Float, h: Float) {
            val cx = w / 2f
            val cy = h * .84f

            telegramRect = RectF(
                cx - 115f,
                cy - 27f,
                cx + 115f,
                cy + 27f
            )

            p.shader = null
            p.clearShadowLayer()
            p.style = Paint.Style.FILL

            p.color = Color.argb(105, 20, 20, 22)

            c.drawRoundRect(
                telegramRect,
                40f,
                40f,
                p
            )

            p.style = Paint.Style.STROKE
            p.strokeWidth = 1f
            p.color = Color.argb(100, 210, 210, 210)

            c.drawRoundRect(
                telegramRect,
                40f,
                40f,
                p
            )

            p.style = Paint.Style.FILL
            p.color = Color.WHITE

            val text = "spamblock7"

            p.textSize = 19f
            p.typeface = Typeface.DEFAULT
            p.textAlign = Paint.Align.LEFT

            val textWidth = p.measureText(text)
            val iconWidth = 25f
            val gap = 12f

            val totalWidth = iconWidth + gap + textWidth
            val startX = cx - totalWidth / 2f

            val iconPath = Path().apply {
                moveTo(startX, cy - 5f)
                lineTo(startX + 27f, cy - 13f)
                lineTo(startX + 19f, cy + 10f)
                lineTo(startX + 12f, cy + 3f)
                lineTo(startX + 8f, cy + 7f)
                lineTo(startX + 8f, cy - 1f)
                close()
            }

            p.style = Paint.Style.FILL
            c.drawPath(iconPath, p)

            p.style = Paint.Style.STROKE
            p.strokeWidth = 1.2f
            p.strokeCap = Paint.Cap.ROUND
            p.strokeJoin = Paint.Join.ROUND

            val detail = Path().apply {
                moveTo(startX + 8f, cy - 1f)
                lineTo(startX + 19f, cy - 8f)
                lineTo(startX + 12f, cy + 3f)
            }

            c.drawPath(detail, p)

            p.style = Paint.Style.FILL
            p.color = Color.WHITE

            c.drawText(
                text,
                startX + iconWidth + gap,
                cy + 7f,
                p
            )
        }

        private fun startLoading() {
            if (loading) return

            loading = true
            progress = 0f
            invalidate()

            ValueAnimator.ofFloat(0f, 100f).apply {
                duration = 5000L
                interpolator = DecelerateInterpolator()

                addUpdateListener {
                    progress = it.animatedValue as Float
                    invalidate()
                }

                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        if (!launching) {
                            launching = true
                            openMinecraft()
                        }
                    }
                })

                start()
            }
        }

        private fun openMinecraft() {
            val packageName = "com.mojang.minecraftpe"

            val intent = packageManager
                .getLaunchIntentForPackage(packageName)

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            } else {
                loading = false
                launching = false
                progress = 0f
                invalidate()

                Toast.makeText(
                    this@MainActivity,
                    "Minecraft Bedrock не найден. Установи игру.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.action == MotionEvent.ACTION_UP) {
                val x = event.x / density
                val y = event.y / density

                if (!loading && launchRect.contains(x, y)) {
                    startLoading()
                    return true
                }

                if (telegramRect.contains(x, y)) {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://t.me/spamblock7")
                        )
                    )
                    return true
                }
            }

            return true
        }
    }
}
