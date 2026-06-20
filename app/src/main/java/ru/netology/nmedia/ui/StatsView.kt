package ru.netology.nmedia.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.withStyledAttributes
import ru.netology.nmedia.R
import ru.netology.nmedia.util.AndroidUtils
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
    private var totalSum = 0F

    init {
        context.withStyledAttributes(attrs, R.styleable.StatsView) {
            lineWidth = getDimension(R.styleable.StatsView_lineWidth, lineWidth)
            fontSize = getDimension(R.styleable.StatsView_fontSize, fontSize)
            val resId = getResourceId(R.styleable.StatsView_colors, 0)
            colors = resources.getIntArray(resId).toList()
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
    }

    var data: List<Float> = emptyList()
        set(value) {
            field = value
            totalSum = data.sum()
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
        if (data.isEmpty()) {
            return
        }
        if (totalSum == 0F) {
            return
        }

        //Сохраним цвет первого сегмента
        val firstColor = colors.getOrNull(0) ?: randomColor()

        var startFrom = -90F
        for ((index, datum) in data.withIndex()) {
            val fraction = datum / MAX_VALUE
            paint.color = colors.getOrNull(index) ?: randomColor()
            val angle = 360F * fraction

            canvas.drawArc(oval, startFrom, angle, false, paint)
            startFrom += angle
        }
        //Если есть незаполненное место, дорисуем серым
        if (totalSum < MAX_VALUE) {
            val emptyAngle = ((MAX_VALUE - totalSum) / MAX_VALUE) * 360F
            paint.color = Color.LTGRAY// или любой другой цвет фона
            canvas.drawArc(oval, startFrom, emptyAngle, false, paint)
        }

        //Дорисуем точку в конце, чтобы исправить недочет отрисовки (последний элемент при отрисовке накладывался на первый)
        paint.color = firstColor
        canvas.drawArc(oval, -90F, 0.1F, false, paint)

        canvas.drawText(
            "%.2f%%".format((totalSum / MAX_VALUE) * 100),
            center.x,
            center.y + textPaint.textSize / 4,
            textPaint,
        )
    }

    private fun randomColor() = Random.nextInt(0xFF000000.toInt(), 0xFFFFFFFF.toInt())

    companion object {
        //Добавил константу, которая обозначает максимальное количество для заполнения на 100%
        private const val MAX_VALUE = 2000F
    }
}