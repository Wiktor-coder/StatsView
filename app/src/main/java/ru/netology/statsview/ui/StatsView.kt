package ru.netology.statsview.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.withStyledAttributes
import ru.netology.statsview.R
import ru.netology.statsview.util.AndroidUtils
import kotlin.math.min
import kotlin.random.Random

class StatsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : View(context, attrs, defStyleAttr, defStyleRes) {
    private var radius = 0F
    private var center = PointF(0F, 0F)
    private var oval = RectF(0F, 0F, 0F, 0F)

    private var lineWidth = AndroidUtils.dp(context, 5F).toFloat()
    private var fontSize = AndroidUtils.dp(context, 40F).toFloat()
    private var colors = emptyList<Int>()

    // Для анимации
    private var animator: ValueAnimator? = null
    private var animationProgress = 0f  // 0f = пусто, 1f = полностью заполненный круг
    private var targetData: List<Float> = emptyList()
    private var currentData: List<Float> = emptyList()

    init {
        context.withStyledAttributes(attrs, R.styleable.StatsView) {
            lineWidth = getDimension(R.styleable.StatsView_lineWidth, lineWidth)
            fontSize = getDimension(R.styleable.StatsView_fontSize, fontSize)
            val resId = getResourceId(R.styleable.StatsView_colors, 0)
            if (resId != 0) {
                colors = resources.getIntArray(resId).toList()
            }
        }
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = lineWidth
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = fontSize
        color = Color.BLACK
    }
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = lineWidth
        color = Color.LTGRAY
    }

    var data: List<Float> = emptyList()
        set(value) {
            field = value
            targetData = value
            startAnimation()
        }

    private fun startAnimation() {
        animator?.cancel()

        // Сохраняем текущие данные как начальные
        val startData = currentData
        val endData = targetData

        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 800  // 800 миллисекунд
            interpolator = DecelerateInterpolator()

            addUpdateListener { animation ->
                val progress = animation.animatedValue as Float
                animationProgress = progress

                // Интерполируем значения между начальными и конечными данными
                currentData = if (startData.isEmpty() || endData.isEmpty()) {
                    endData
                } else {
                    val interpolatedData = mutableListOf<Float>()
                    val maxSize = maxOf(startData.size, endData.size)
                    for (i in 0 until maxSize) {
                        val startValue = startData.getOrNull(i) ?: 0f
                        val endValue = endData.getOrNull(i) ?: 0f
                        val interpolatedValue = startValue + (endValue - startValue) * progress
                        interpolatedData.add(interpolatedValue)
                    }
                    interpolatedData
                }

                invalidate()
            }

            start()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        radius = min(w, h) / 2F - lineWidth / 2
        center = PointF(w / 2F, h / 2F)
        oval = RectF(
            center.x - radius, center.y - radius,
            center.x + radius, center.y + radius,
        )
    }

    override fun onDraw(canvas: Canvas) {
        // Рисуем фон (серый круг)
        canvas.drawCircle(center.x, center.y, radius, backgroundPaint)

        if (currentData.isEmpty()) {
            return
        }

        val total = currentData.sum()
        if (total == 0F) return

        var startFrom = -90F
        var remaining = 360F

        // Применяем прогресс анимации к углам
        val progressMultiplier = animationProgress

        for ((index, datum) in currentData.withIndex()) {
            val fullAngle = 360F * (datum / total)
            val angle = fullAngle * progressMultiplier  // Умножаем на прогресс анимации

            if (angle > 0) {
                paint.color = colors.getOrNull(index) ?: randomColor()
                canvas.drawArc(oval, startFrom, angle, false, paint)
            }

            startFrom += fullAngle
            remaining -= fullAngle
        }

        // Показываем процент (тоже анимированный)
        if (currentData.isNotEmpty() && total > 0) {
            val firstPercent = if (progressMultiplier < 1f) {
                (currentData.first() / total * 100) * progressMultiplier
            } else {
                currentData.first() / total * 100
            }
            canvas.drawText(
                "%.1f%%".format(firstPercent),
                center.x,
                center.y + textPaint.textSize / 4,
                textPaint,
            )
        }
    }

    private fun randomColor() = Random.nextInt(0xFF000000.toInt(), 0xFFFFFFFF.toInt())
}