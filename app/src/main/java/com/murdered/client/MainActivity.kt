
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
import kotlin.math.*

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

        private var density = resources.displayMetrics.density

        private fun dp(v: Float) = v * density

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val save = canvas.save()
            canvas.scale(density, density)

            val w = width / density
            val h = height / density

            drawBackground(canvas, w, h)
            drawVersion(canvas, w)
            drawLogo(canvas, w, h)

            if (loading) {
                drawProgress(canvas, w, h)
            } else {
                drawLaunch(canvas, w, h)
            }

            drawTelegram(canvas, w, h)

            canvas.restoreToCount(save)
        }

        private fun drawBackground(
            c: Canvas, w: Float, h: Float
        ) {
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
                        Color.argb(95, 130, 130, 135),
                        Color.argb(35, 75, 75, 80),
                        Color.TRANSPARENT
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                c.drawRect(0f, 0f, w, h, p)
            }

            p.shader = null

            p.style = Paint.Style.STROKE
            p.strokeWidth = 1.5f
            p.color = Color.argb(45, 220, 220, 225)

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

        private fun drawVersion(c: Canvas, w: Float) {
            val box = RectF(
                w - 235f, 20f,
                w - 20f, 82f
            )

            p.color = Color.argb(125, 15, 15, 17)
            p.style = Paint.Style.FILL
            c.drawRoundRect(box, 35f, 35f, p)

            p.color = Color.argb(120, 220, 220, 220)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 1f
            c.drawRoundRect(box, 35f, 35f, p)
            p.style = Paint.Style.FILL

            p.color = Color.WHITE
            p.textAlign = Paint.Align.LEFT
            p.textSize = 13f
            p.typeface = Typeface.DEFAULT

            c.drawText(
                "Нужна версия Minecraft",
                box.left + 15f,
                box.top + 25f,
                p
            )

            p.textSize = 19f
            p.typeface = Typeface.DEFAULT_BOLD

            c.drawText(
                "1.26.50.04",
                box.left + 15f,
                box.top + 48f,
                p
            )
        }

        private fun drawLogo(
            c: Canvas, w: Float, h: Float
        ) {
            val cx = w / 2f
            val y = h * .285f

            p.textAlign = Paint.Align.CENTER
            p.textSize = 155f
            p.typeface = Typeface.create(
                "sans-serif-black",
                Typeface.BOLD
            )

            p.setShadowLayer(
                16f, 0f, 0f,
                Color.argb(180, 210, 220, 235)
            )

            p.shader = LinearGradient(
                0f, y - 100f,
                0f, y + 60f,
                intArrayOf(
                    Color.WHITE,
                    Color.rgb(115, 120, 130),
                    Color.rgb(235, 240, 245),
                    Color.rgb(100, 105, 115)
                ),
                null,
                Shader.TileMode.CLAMP
            )

            c.drawText("M", cx, y + 40f, p)

            p.clearShadowLayer()
            p.shader = null

            p.style = Paint.Style.STROKE
            p.strokeWidth = 1.2f
            p.color = Color.argb(180, 240, 245, 255)
            c.drawText("M", cx, y + 40f, p)

            p.style = Paint.Style.FILL
            p.color = Color.WHITE
            p.textSize = 29f
            p.typeface = Typeface.create(
                "sans-serif-light",
                Typeface.NORMAL
            )

            c.drawText(
                "M U R D E R E D",
                cx,
                y + 110f,
                p
            )
        }

        private fun drawLaunch(
            c: Canvas, w: Float, h: Float
        ) {
            val cx = w / 2f
            val cy = h * .59f

            launchRect = RectF(
                cx - 175f,
                cy - 35f,
                cx + 175f,
                cy + 35f
            )

            p.color = Color.WHITE
            c.drawRoundRect(
                launchRect, 45f, 45f, p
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

        private fun drawProgress(
            c: Canvas, w: Float, h: Float
        ) {
            val cx = w / 2f
            val cy = h * .59f

            val bar = RectF(
                cx - 175f,
                cy - 6f,
                cx + 175f,
                cy + 6f
            )

            p.color = Color.rgb(48, 48, 50)
            c.drawRoundRect(bar, 20f, 20f, p)

            val fill = RectF(
                bar.left,
                bar.top,
                bar.left + bar.width() * progress / 100f,
                bar.bottom
            )

            p.color = Color.WHITE
            p.setShadowLayer(
                8f, 0f, 0f,
                Color.argb(130, 255, 255, 255)
            )

            c.drawRoundRect(fill, 20f, 20f, p)
            p.clearShadowLayer()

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

        private fun drawTelegram(
            c: Canvas, w: Float, h: Float
        ) {
            val cx = w / 2f
            val cy = h * .84f

            telegramRect = RectF(
                cx - 115f,
                cy - 27f,
                cx + 115f,
                cy + 27f
            )

            p.color = Color.argb(105, 20, 20, 22)
            c.drawRoundRect(
                telegramRect, 40f, 40f, p
            )

            p.style = Paint.Style.STROKE
            p.strokeWidth = 1f
            p.color = Color.argb(100, 210, 210, 210)
            c.drawRoundRect(
                telegramRect, 40f, 40f, p
            )
            p.style = Paint.Style.FILL

            p.textAlign = Paint.Align.CENTER
            p.textSize = 19f
            p.typeface = Typeface.DEFAULT
            p.color = Color.WHITE

            c.drawText(
                "✈  spamblock7",
                cx,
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