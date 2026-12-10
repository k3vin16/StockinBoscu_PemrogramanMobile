package com.pnm.stockinboscu.ui

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.pnm.stockinboscu.R
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.NumberFormat
import java.util.Locale

object HomeDashboardHelper {

    // 1. Count-Up Animation untuk Nominal Penjualan (Rupiah)
    fun animateSalesCountUp(textView: TextView, targetAmount: Long, durationMs: Long = 1100L) {
        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
            maximumFractionDigits = 0
        }
        val animator = ValueAnimator.ofFloat(0f, targetAmount.toFloat())
        animator.duration = durationMs
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener { animation ->
            val currentVal = (animation.animatedValue as Float).toLong()
            textView.text = formatter.format(currentVal).replace("Rp", "Rp")
        }
        animator.start()
    }

    // 2. Fade-In Header & Fade-Up Kartu Statistik
    fun runEntranceAnimations(header: View, statCard1: View, statCard2: View) {
        header.alpha = 0f
        header.animate()
            .alpha(1f)
            .setDuration(450L)
            .start()

        listOf(statCard1, statCard2).forEachIndexed { index, card ->
            card.alpha = 0f
            card.translationY = 36f
            card.scaleX = 0.96f
            card.scaleY = 0.96f
            card.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(120L * (index + 1))
                .setDuration(450L)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    // 3. Pulse Notification Badge & Sparkle AI Micro-Animation
    fun startAmbientAnimations(notificationBadge: View, aiSparkleIcon: ImageView) {
        val pulse = ObjectAnimator.ofPropertyValuesHolder(
            notificationBadge,
            PropertyValuesHolder.ofFloat("scaleX", 1f, 1.35f, 1f),
            PropertyValuesHolder.ofFloat("scaleY", 1f, 1.35f, 1f),
            PropertyValuesHolder.ofFloat("alpha", 1f, 0.55f, 1f)
        ).apply {
            duration = 1400L
            repeatCount = ValueAnimator.INFINITE
        }
        pulse.start()

        val sparkle = ObjectAnimator.ofPropertyValuesHolder(
            aiSparkleIcon,
            PropertyValuesHolder.ofFloat("rotation", -8f, 8f, -8f),
            PropertyValuesHolder.ofFloat("scaleX", 0.94f, 1.08f, 0.94f),
            PropertyValuesHolder.ofFloat("scaleY", 0.94f, 1.08f, 0.94f)
        ).apply {
            duration = 2200L
            repeatCount = ValueAnimator.INFINITE
        }
        sparkle.start()
    }

    // 4. Scale Effect saat Tombol Ditekan
    fun applyPressScaleEffect(view: View) {
        view.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(100).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }
            false
        }
    }

    // 5. Konfigurasi Smooth Area Chart Modern Emerald
    fun setupSmoothAreaChart(
        context: Context,
        chart: LineChart,
        entries: List<Entry>,
        labels: List<String>
    ) {
        val dataSet = LineDataSet(entries, "Penjualan").apply {
            mode = LineDataSet.Mode.CUBIC_BEZIER
            cubicIntensity = 0.2f
            color = Color.parseColor("#059669")
            lineWidth = 2.8f
            setDrawCircles(true)
            setCircleColor(Color.parseColor("#059669"))
            circleHoleColor = Color.WHITE
            circleRadius = 4.5f
            circleHoleRadius = 2.5f
            setDrawValues(false)
            setDrawFilled(true)
            fillDrawable = ContextCompat.getDrawable(context, R.drawable.bg_chart_area_gradient)
            highLightColor = Color.parseColor("#10B981")
            enableDashedHighlightLine(10f, 5f, 0f)
        }

        chart.apply {
            data = LineData(dataSet)
            description.isEnabled = false
            legend.isEnabled = false
            setTouchEnabled(true)
            setPinchZoom(false)
            setScaleEnabled(false)
            extraBottomOffset = 8f

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                valueFormatter = IndexAxisValueFormatter(labels)
                textColor = Color.parseColor("#64748B")
                textSize = 11f
                setDrawGridLines(false)
                setDrawAxisLine(false)
                granularity = 1f
            }

            axisLeft.apply {
                textColor = Color.parseColor("#64748B")
                textSize = 11f
                gridColor = Color.parseColor("#E2E8F0")
                gridLineWidth = 0.8f
                setDrawAxisLine(false)
                axisMinimum = 0f
            }

            axisRight.isEnabled = false
            animateX(850)
            invalidate()
        }
    }
}