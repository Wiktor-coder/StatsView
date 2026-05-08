package ru.netology.statsview.ui

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import ru.netology.statsview.R

class StatsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private val pieChart: PieChart
    private var _progress = 100
    private var fullData = listOf(25f, 25f, 25f, 25f)
    private var colors = listOf(
        Color.parseColor("#FF5252"),
        Color.parseColor("#FF4081"),
        Color.parseColor("#E040FB"),
        Color.parseColor("#7C4DFF")
    )

    var progress: Int
        get() = _progress
        set(value) {
            _progress = value.coerceIn(0, 100)
            updateChart()
        }

    var data: List<Float>
        get() = fullData
        set(value) {
            fullData = value
            updateChart()
        }

    init {
        View.inflate(context, R.layout.view_stats, this)
        pieChart = findViewById(R.id.pieChart)

        // Настройка внешнего вида
        setupChart()

        // Чтение атрибутов из XML
        context.theme.obtainStyledAttributes(attrs, R.styleable.StatsView, 0, 0).apply {
            try {
                val colorsResId = getResourceId(R.styleable.StatsView_colors, 0)
                if (colorsResId != 0) {
                    val colorArray = resources.getIntArray(colorsResId)
                    if (colorArray.isNotEmpty()) {
                        colors = colorArray.toList()
                    }
                }

                val lineWidth = getDimension(R.styleable.StatsView_lineWidth, 20f)
                pieChart.setHoleRadius((100 - lineWidth / 4).toFloat())
                pieChart.setTransparentCircleRadius((100 - lineWidth / 5).toFloat())

            } finally {
                recycle()
            }
        }

        updateChart()
    }

    private fun setupChart() {
        pieChart.apply {
            // Центральное отверстие (для кольцевой диаграммы)
            setHoleRadius(55f)
            setTransparentCircleRadius(60f)
            setDrawHoleEnabled(true)

            // Текст в центре
            setDrawCenterText(true)
            setCenterTextSize(24f)
            setCenterTextColor(Color.BLACK)

            // Анимация
            animateY(1000)

            // Легенда
            legend.isEnabled = true
            legend.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
            legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
            legend.orientation = Legend.LegendOrientation.HORIZONTAL
            legend.setDrawInside(false)
            legend.textSize = 12f

            // Описания
            description.isEnabled = false

            // Дополнительные настройки
            isRotationEnabled = false
            setTouchEnabled(false)
            setUsePercentValues(true)
        }
    }

    private fun updateChart() {
        // Определяем, сколько сегментов показывать
        val segmentCount = when {
            _progress >= 100 -> 4
            _progress >= 75 -> 3
            _progress >= 50 -> 2
            _progress >= 25 -> 1
            else -> 0
        }

        // Создаем записи для отображаемых сегментов
        val entries = mutableListOf<PieEntry>()
        val displayColors = mutableListOf<Int>()

        for (i in 0 until segmentCount) {
            if (i < fullData.size) {
                entries.add(PieEntry(fullData[i], "Сегмент ${i + 1}"))
                if (i < colors.size) {
                    displayColors.add(colors[i])
                }
            }
        }

        // Если прогресс меньше 100%, добавляем "незаполненную" часть
        if (_progress < 100 && _progress > 0) {
            val remainingPercent = 100 - (_progress / 25 * 25)
            if (remainingPercent > 0) {
                entries.add(PieEntry(remainingPercent.toFloat(), ""))
                displayColors.add(Color.LTGRAY)
            }
        }

        if (entries.isEmpty()) {
            pieChart.clear()
            pieChart.centerText = "0%"
            return
        }

        val dataSet = PieDataSet(entries, "").apply {
            colors = displayColors
            setDrawValues(true)
            valueTextSize = 14f
            valueTextColor = Color.WHITE
            valueFormatter = PercentFormatter(pieChart)
            setUsingSliceColorAsValueLineColor(true)

            // Настройка внешнего вида сегментов
            sliceSpace = 3f  // Отступы между сегментами
            selectionShift = 0f
            xValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
            yValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
        }

        val pieData = PieData(dataSet)
        pieChart.data = pieData

        // Обновляем текст в центре
        val displayProgress = when {
            segmentCount == 4 -> 100
            segmentCount == 3 -> 75
            segmentCount == 2 -> 50
            segmentCount == 1 -> 25
            else -> 0
        }
        pieChart.centerText = "${displayProgress}%"

        pieChart.invalidate()
    }

    // Метод для установки цветов
    fun setColors(colorList: List<Int>) {
        colors = colorList
        updateChart()
    }

    // Метод для анимации
    fun animateChart(duration: Long = 1000) {
        pieChart.animateY(duration.toInt())
    }
}