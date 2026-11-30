
package com.murdered.client

import android.app.Activity
import android.os.Bundle
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.view.*
import android.view.animation.DecelerateInterpolator
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        window.navigationBarColor = Color.BLACK
        window.statusBarColor = Color.BLACK

        setContentView(LauncherView())
    }

    inner class LauncherView : View(this@MainActivity) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var progress = 0f
        private var loading = false
        private var finished = false

        private var buttonBounds = RectF()
        private var telegramBounds = RectF()

        private val white = Color.WHITE

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            canvas.drawColor(Color.rgb(9, 9, 11))

            drawBackground(canvas, w, h)
            drawVersion(canvas, w)
            drawLogo(canvas, w, h)

            if (!loading) {
                drawLaunchButton(canvas, w, h)
            } else {
                drawProgress(canvas, w, h)
            }

            drawTelegram(canvas, w, h)
        }

        private fun drawBackground(
            canvas: Canvas,
            w: Float,
            h: Float
        ) {
            val glow = listOf(
                Triple(w * 0.15f, h * 0.15f, w * 0.7f),
                Triple(w * 0.85f, h * 0.42f, w * 0.6f),
                Triple(w * 0.25f, h * 0.78f, w * 0.65f)
            )

            for ((x, y, radius) in glow) {
                paint.shader = RadialGradient(
                    x, y, radius,
                    intArrayOf(
                        Color.rgb(65, 65, 68),
                        Color.rgb(30, 30, 32),
                        Color.TRANSPARENT
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )

                canvas.drawRect(0f, 0f, w, h, paint)
            }

            paint.shader = null
            paint.color = Color.argb(35, 255, 255, 255)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f

            val wave = Path().apply {
                moveTo(-20f, h * 0.38f)
                cubicTo(
                    w * 0.25f, h * 0.25f,
                    w * 0.45f, h * 0.53f,
                    w * 0.65f, h * 0.36f
                )
                cubicTo(
                    w * 0.82f, h * 0.25f,
                    w * 0.95f, h * 0.38f,
                    w + 20f, h * 0.34f
                )
            }

            canvas.drawPath(wave, paint)
            paint.style = Paint.Style.FILL
        }

        private fun drawVersion(canvas: Canvas, w: Float) {
            val box = RectF(
                w - 235f, 24f,
                w - 20f, 92f
            )

            paint.color = Color.argb(100, 100, 100, 100)
            canvas.drawRoundRect(box, 35f, 35f, paint)

            paint.color = white
            paint.textSize = 13f
            paint.textAlign = Paint.Align.LEFT

            canvas.drawText(
                "Нужна версия Minecraft",
                box.left + 16f,
                box.top + 27f,
                paint
            )

            paint.textSize = 19f
            paint.typeface = Typeface.DEFAULT_BOLD

            canvas.drawText(
                "1.26.50.04",
                box.left + 16f,
                box.top + 53f,
                paint
            )

            paint.typeface = Typeface.DEFAULT
        }

        private fun drawLogo(
            canvas: Canvas,
            w: Float,
            h: Float
        ) {
            val centerX = w / 2f
            val logoY = h * 0.25f

            paint.setShadowLayer(
                18f, 0f, 0f, Color.LTGRAY
            )

            paint.shader = LinearGradient(
                0f, logoY - 70f,
                0f, logoY + 70f,
                intArrayOf(
                    Color.WHITE,
                    Color.rgb(125, 130, 140),
                    Color.WHITE
                ),
                null,
                Shader.TileMode.CLAMP
            )

            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 145f
            paint.typeface = Typeface.create(
                "sans-serif-black",
                Typeface.BOLD
            )

            canvas.drawText(
                "M",
                centerX,
                logoY + 45f,
                paint
            )

            paint.clearShadowLayer()
            paint.shader = null

            paint.color = white
            paint.textSize = 29f
            paint.typeface = Typeface.DEFAULT

            canvas.drawText(
                "M U R D E R E D",
                centerX,
                logoY + 120f,
                paint
            )
        }

        private fun drawLaunchButton(
            canvas: Canvas,
            w: Float,
            h: Float
        ) {
            val cx = w / 2f
            val cy = h * 0.49f

            buttonBounds = RectF(
                cx - w * 0.34f,
                cy - 42f,
                cx + w * 0.34f,
                cy + 42f
            )

            paint.color = white

            canvas.drawRoundRect(
                buttonBounds, 50f, 50f, paint
            )

            paint.color = Color.rgb(25, 25, 25)
            paint.textSize = 25f
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.DEFAULT_BOLD

            canvas.drawText(
                "L A U N C H",
                cx,
                cy + 9f,
                paint
            )

            paint.typeface = Typeface.DEFAULT
        }

        private fun drawProgress(
            canvas: Canvas,
            w: Float,
            h: Float
        ) {
            val cx = w / 2f
            val cy = h * 0.49f

            val bar = RectF(
                cx - w * 0.34f,
                cy - 8f,
                cx + w * 0.34f,
                cy + 8f
            )

            paint.color = Color.rgb(45, 45, 45)
            canvas.drawRoundRect(
                bar, 20f, 20f, paint
            )

            val filled = RectF(
                bar.left,
                bar.top,
                bar.left + bar.width() * progress,
                bar.bottom
            )

            paint.color = white
            canvas.drawRoundRect(
                filled, 20f, 20f, paint
            )

            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 23f
            paint.color = white

            val percent = if (finished) 100 else progress.toInt()

            canvas.drawText(
                "$percent%",
                cx,
                cy + 52f,
                paint
            )
        }

        private fun drawTelegram(
            canvas: Canvas,
            w: Float,
            h: Float
        ) {
            val cx = w / 2f
            val cy = h * 0.78f

            telegramBounds = RectF(
                cx - 115f,
                cy - 31f,
                cx + 115f,
                cy + 31f
            )

            paint.color = Color.argb(90, 100, 100, 100)

            canvas.drawRoundRect(
                telegramBounds, 50f, 50f, paint
            )

            paint.color = white
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 19f

            canvas.drawText(
                "✈  spamblock7",
                cx,
                cy + 7f,
                paint
            )
        }

        private fun startLoading() {
            if (loading) return

            loading = true
            progress = 0f
            invalidate()

            ValueAnimator.ofFloat(0f, 100f).apply {
                duration = 8000L
                interpolator = DecelerateInterpolator()

                addUpdateListener {
                    progress = it.animatedValue as Float
                    invalidate()
                }

                addListener(object :
                    android.animation.AnimatorListenerAdapter() {

                    override fun onAnimationEnd(
                        animation: android.animation.Animator
                    ) {
                        finished = true
                        invalidate()

                        Toast.makeText(
                            this@MainActivity,
                            "Загрузка завершена",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })

                start()
            }
        }

        override fun onTouchEvent(
            event: MotionEvent
        ): Boolean {

            if (event.action == MotionEvent.ACTION_UP) {

                if (!loading &&
                    buttonBounds.contains(event.x, event.y)
                ) {
                    startLoading()
                    return true
                }

                if (telegramBounds.contains(
                        event.x, event.y
                    )
                ) {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://t.me/spamblock7")
                    )

                    startActivity(intent)
                    return true
                }
            }

            return true
        }
    }
}