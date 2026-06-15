package com.example.sleeptracker.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.sleeptracker.R
import com.example.sleeptracker.data.SleepEntry
import java.text.SimpleDateFormat
import java.util.Locale

class SleepBarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var sleepEntries: List<SleepEntry> = emptyList()
    private var sleepGoalHours: Float = 8f

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 32f
        textAlign = Paint.Align.CENTER
    }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 2f
        style = Paint.Style.STROKE
    }

    private val goalLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 3f
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(15f, 10f), 0f)
    }

    private val goalTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 28f
        style = Paint.Style.FILL
    }

    private val colorAccentLavender = ContextCompat.getColor(context, R.color.accent_lavender)
    private val colorAccentBlue = ContextCompat.getColor(context, R.color.accent_blue)
    private val colorPrimaryLight = ContextCompat.getColor(context, R.color.primary_light)
    private val colorTextSlate = ContextCompat.getColor(context, R.color.text_slate_400)
    private val colorQualityVeryBad = ContextCompat.getColor(context, R.color.quality_very_bad)

    fun setData(entries: List<SleepEntry>, goalHours: Float) {
        this.sleepEntries = entries.take(7).reversed()
        this.sleepGoalHours = if (goalHours > 0) goalHours else 8f
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val width = width.toFloat()
        val height = height.toFloat()
        
        val leftPadding = 80f
        val rightPadding = 40f
        val topPadding = 40f
        val bottomPadding = 80f
        
        val graphWidth = width - leftPadding - rightPadding
        val graphHeight = height - topPadding - bottomPadding

        linePaint.color = colorPrimaryLight
        textPaint.color = colorTextSlate
        textPaint.textAlign = Paint.Align.RIGHT
        
        val maxDurationVal = 12f
        val gridLines = 4
        for (i in 0..gridLines) {
            val ratio = i.toFloat() / gridLines
            val y = topPadding + graphHeight * (1 - ratio)
            canvas.drawLine(leftPadding, y, width - rightPadding, y, linePaint)
            
            val labelValue = (ratio * maxDurationVal).toInt()
            canvas.drawText("${labelValue}ч", leftPadding - 15f, y + 10f, textPaint)
        }

        if (sleepGoalHours > 0f && sleepGoalHours <= maxDurationVal) {
            val goalRatio = sleepGoalHours / maxDurationVal
            val goalY = topPadding + graphHeight * (1 - goalRatio)
            
            goalLinePaint.color = colorAccentLavender
            canvas.drawLine(leftPadding, goalY, width - rightPadding, goalY, goalLinePaint)
            
            goalTextPaint.color = colorAccentLavender
            goalTextPaint.textAlign = Paint.Align.RIGHT
            val goalLabel = String.format(Locale.US, "Цель: %.1fч", sleepGoalHours)
            canvas.drawText(goalLabel, width - rightPadding - 10f, goalY - 10f, goalTextPaint)
        }

        if (sleepEntries.isEmpty()) {
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = colorTextSlate
            textPaint.textSize = 36f
            canvas.drawText(
                "Нет данных для графика",
                width / 2f,
                height / 2f,
                textPaint
            )
            return
        }

        val barCount = sleepEntries.size
        val gapRatio = 0.3f
        val totalBarSpace = graphWidth / barCount
        val barWidth = totalBarSpace * (1 - gapRatio)
        val barGap = totalBarSpace * gapRatio

        val dateFormat = SimpleDateFormat("dd/MM", Locale.getDefault())

        textPaint.textSize = 28f

        for (i in 0 until barCount) {
            val entry = sleepEntries[i]
            val duration = entry.durationHours.toFloat()
            
            val xStart = leftPadding + (i * totalBarSpace) + (barGap / 2)
            val xEnd = xStart + barWidth
            
            val durationRatio = (duration / maxDurationVal).coerceAtMost(1f)
            val yEnd = topPadding + graphHeight
            val yStart = yEnd - (graphHeight * durationRatio)

            if (duration >= sleepGoalHours) {
                barPaint.color = colorAccentBlue
            } else if (duration < 5f) {
                barPaint.color = colorQualityVeryBad
            } else {
                barPaint.color = colorAccentLavender
            }

            val rect = RectF(xStart, yStart, xEnd, yEnd)
            canvas.drawRoundRect(rect, 10f, 10f, barPaint)

            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = ContextCompat.getColor(context, R.color.text_slate_100)
            val valueY = yStart - 10f
            if (valueY > topPadding) {
                canvas.drawText(String.format(Locale.US, "%.1f", duration), (xStart + xEnd) / 2, valueY, textPaint)
            }

            val dateLabel = dateFormat.format(entry.bedTimeMilli)
            textPaint.color = colorTextSlate
            canvas.drawText(
                dateLabel,
                (xStart + xEnd) / 2,
                yEnd + 45f,
                textPaint
            )
        }
    }
}
