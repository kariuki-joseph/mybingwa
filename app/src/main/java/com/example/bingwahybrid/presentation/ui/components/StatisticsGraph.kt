package com.example.bingwahybrid.presentation.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import co.yml.charts.axis.AxisData
import co.yml.charts.common.model.Point
import co.yml.charts.ui.linechart.LineChart
import co.yml.charts.ui.linechart.model.GridLines
import co.yml.charts.ui.linechart.model.IntersectionPoint
import co.yml.charts.ui.linechart.model.Line
import co.yml.charts.ui.linechart.model.LineChartData
import co.yml.charts.ui.linechart.model.LinePlotData
import co.yml.charts.ui.linechart.model.LineStyle
import co.yml.charts.ui.linechart.model.SelectionHighlightPoint
import co.yml.charts.ui.linechart.model.SelectionHighlightPopUp
import co.yml.charts.ui.linechart.model.ShadowUnderLine
import com.example.bingwahybrid.domain.model.AgentCommission
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.ceil

@Composable
fun StatisticsGraph(
    modifier: Modifier = Modifier,
    agentCommissions: List<AgentCommission>,
) {
    val minCommission = agentCommissions.minOf { it.amount }
    val maxCommission = agentCommissions.maxOf { it.amount }

    fun roundUpToNearest(value: Float, multiple: Float): Float {
        return (ceil(value / multiple) * multiple).toFloat()
    }

    fun getBestMultiple(value: Float): Float {
        return if (value > 50) 10f else 5f
    }

    val sortedCommissions = agentCommissions.sortedBy { it.time }

    // Map the sorted agent commissions to Points with continuous time as `x`
    val pointsData: List<Point> = sortedCommissions.map { commission ->
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Africa/Nairobi")).apply {
            timeInMillis = commission.time
        }
        val hour = calendar.get(Calendar.HOUR_OF_DAY).toFloat()
        val minute = calendar.get(Calendar.MINUTE).toFloat()
        val x = hour + (minute / 60) // Calculate continuous time as a float (e.g., 14.5 for 2:30 PM)

        val y = if (maxCommission != minCommission) {
            (commission.amount - minCommission).toFloat() / (maxCommission - minCommission) * 100f
        } else {
            50f
        }
        Point(x, y)
    }

    val bestMultiple = getBestMultiple(maxCommission.toFloat())
    val maxY = roundUpToNearest(maxCommission.toFloat(), bestMultiple)
    val ySteps = (maxY / bestMultiple).toInt()

    val xAxisData = AxisData.Builder()
        .axisStepSize(15.dp)
        .steps(24)
        .axisLineColor(MaterialTheme.colorScheme.primaryContainer)
        .labelData { i ->
            if (i % 2 == 0) {
                "$i.00"
            } else ""
        }
        .axisLabelFontSize(TextUnit(11F, TextUnitType.Sp))
        .labelAndAxisLinePadding(5.dp)
        .build()

    val yAxisData = AxisData.Builder()
        .steps(ySteps)
        .axisLabelFontSize(TextUnit(11F, TextUnitType.Sp))
        .axisLineColor(MaterialTheme.colorScheme.primaryContainer)
        .labelAndAxisLinePadding(25.dp)
        .labelData { i ->
            val scale = maxY / ySteps
            (i * scale).toInt().toString()
        }
        .build()

    val lineChartData = LineChartData(
        linePlotData = LinePlotData(
            lines = listOf(
                Line(
                    dataPoints = pointsData,
                    lineStyle = LineStyle(
                        color = MaterialTheme.colorScheme.primary,
                        width = 3f
                    ),
                    intersectionPoint = IntersectionPoint(
                        color = MaterialTheme.colorScheme.primary,
                        radius = 2.5.dp
                    ),
                    selectionHighlightPoint = SelectionHighlightPoint(),
                    shadowUnderLine = ShadowUnderLine(),
                    selectionHighlightPopUp = SelectionHighlightPopUp()
                )
            ),
        ),
        xAxisData = xAxisData,
        yAxisData = yAxisData,
        gridLines = GridLines(),
        backgroundColor = Color.White
    )

    LineChart(
        modifier = modifier
            .wrapContentWidth()
            .height(300.dp), lineChartData = lineChartData
    )
}

@Preview(showBackground = true)
@Composable
private fun StatisticsGraphPreview() {
    val agentCommissions = listOf(
        AgentCommission(id = 14, amount = 54, time = 1731512400000),
        AgentCommission(id = 23, amount = 94, time = 1731493200000),
        AgentCommission(id = 11, amount = 170, time = 1731502800000),
        AgentCommission(id = 57, amount = 53, time = 1731498000000),
        AgentCommission(id = 82, amount = 77, time = 1731507600000),
        AgentCommission(id = 82, amount = 77, time = System.currentTimeMillis()),
    )

    StatisticsGraph(
        modifier = Modifier.height(250.dp),
        agentCommissions = agentCommissions
    )
}