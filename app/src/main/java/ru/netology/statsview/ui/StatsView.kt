package ru.netology.statsview.ui

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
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

    private var lineWidth = AndroidUtils.dp(context, 20F).toFloat()
    private var fontSize = AndroidUtils.dp(context, 40F).toFloat()
    private var colors = emptyList<Int>()
    private var gapBetweenSegments = 4f  // Увеличил отступ для наглядности

    // Угол одного сегмента = 90 градусов (четверть круга)
    private val SEGMENT_ANGLE = 90f

    init {
        context.withStyledAttributes(attrs, R.styleable.StatsView) {
            lineWidth = getDimension(R.styleable.StatsView_lineWidth, lineWidth)
            fontSize = getDimension(R.styleable.StatsView_fontSize, fontSize)
            val resId = getResourceId(R.styleable.StatsView_colors, 0)
            if (resId != 0) {
                colors = resources.getIntArray(resId).toList()
            }
            gapBetweenSegments = getFloat(R.styleable.StatsView_segmentGap, gapBetweenSegments)
        }
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = lineWidth
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = lineWidth
        strokeCap = Paint.Cap.ROUND
        color = Color.LTGRAY
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = fontSize
        color = Color.BLACK
    }

    // Все данные (4 сегмента)
    var fullData: List<Float> = listOf(25F, 25F, 25F, 25F)
        set(value) {
            field = value
            updateDataByProgress()
        }

    // Текущие данные для отображения (зависят от прогресса)
    var data: List<Float> = emptyList()
        private set

    private var _progress = 100
    var progress: Int
        get() = _progress
        set(value) {
            _progress = value.coerceIn(0, 100)
            updateDataByProgress()
        }

    private fun updateDataByProgress() {
        val segmentCount = when {
            _progress >= 100 -> 4
            _progress >= 75 -> 3
            _progress >= 50 -> 2
            _progress >= 25 -> 1
            else -> 0
        }

        data = if (segmentCount == 0) emptyList()
        else fullData.take(segmentCount)

        invalidate()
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
        // Рисуем фоновый круг
//        if (data.size < 4) {
//            backgroundPaint.color = Color.LTGRAY
//            canvas.drawArc(oval, -90F, 360F, false, backgroundPaint)
//        }

        if (data.isEmpty()) {
            canvas.drawText(
                "0%",
                center.x,
                center.y + textPaint.textSize / 4,
                textPaint,
            )
            return
        }

        // Начальные углы для каждого сегмента (отсчет от -90°)
        val startAngles = listOf(-90f, 0f, 90f, 180f)

        // Реальный угол сегмента с учетом отступа
        val actualSegmentAngle = SEGMENT_ANGLE - gapBetweenSegments

        // Половина отступа для центрирования пробела между сегментами
        val halfGap = gapBetweenSegments / 2

        for (index in data.indices) {
            val startAngle = startAngles[index]
            paint.color = colors.getOrNull(index) ?: randomColor()

            // Сдвигаем начало на половину отступа, чтобы пробел был между сегментами
            val adjustedStartAngle = startAngle + halfGap

            canvas.drawArc(oval, adjustedStartAngle, actualSegmentAngle, false, paint)
        }

        // Рисуем текст в центре
        val displayProgress = when {
            data.size == 4 -> 100
            data.size == 3 -> 75
            data.size == 2 -> 50
            data.size == 1 -> 25
            else -> 0
        }

        canvas.drawText(
            "$displayProgress%",
            center.x,
            center.y + textPaint.textSize / 4,
            textPaint,
        )
    }

    private fun randomColor(): Int {
        return Color.rgb(
            Random.nextInt(100, 255),
            Random.nextInt(100, 255),
            Random.nextInt(100, 255)
        )
    }
}