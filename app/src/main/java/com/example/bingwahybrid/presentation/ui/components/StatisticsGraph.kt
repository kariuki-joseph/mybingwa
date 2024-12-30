package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.model.AgentCommission
import ir.ehsannarmani.compose_charts.LineChart
import ir.ehsannarmani.compose_charts.models.AnimationMode
import ir.ehsannarmani.compose_charts.models.DotProperties
import ir.ehsannarmani.compose_charts.models.DrawStyle
import ir.ehsannarmani.compose_charts.models.GridProperties
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelProperties
import ir.ehsannarmani.compose_charts.models.Line
import ir.ehsannarmani.compose_charts.models.PopupProperties
import ir.ehsannarmani.compose_charts.models.StrokeStyle
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun StatisticsGraph(
    modifier: Modifier = Modifier,
    agentCommissions: List<AgentCommission>,
) {
    val labels = agentCommissions.map { formatDate(it.date) }
    val values = agentCommissions.map { it.amount }

    LineChart(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        minValue = 0.0,
        maxValue = values.maxOrNull() ?: 0.0,
        indicatorProperties = HorizontalIndicatorProperties(
            enabled = true,
            textStyle = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.secondary
            ),
        ),
        popupProperties = PopupProperties(
            enabled = true,
            mode = PopupProperties.Mode.PointMode(),
            animationSpec = tween(300),
            duration = 5000L,
            textStyle = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            cornerRadius = 8.dp,
            contentHorizontalPadding = 4.dp,
            contentVerticalPadding = 2.dp,
            contentBuilder = { value ->
                "Ksh. %.2f".format(value)
            }
        ),
        data = remember {
            listOf(
                Line(
                    label = "Agent Commissions",
                    curvedEdges = false,
                    dotProperties = DotProperties(
                        enabled = true,
                        radius = 4.dp,
                        color = SolidColor(Color.Red),
                        strokeWidth = 3.dp,
                        strokeStyle = StrokeStyle.Normal,
                        animationEnabled = true,
                        animationSpec = tween(500)
                    ),
                    values = values,
                    color = SolidColor(Color(0xFF009544)),
                    firstGradientFillColor = Color(0xFF009544).copy(alpha = .5f),
                    secondGradientFillColor = Color.Transparent,
                    strokeAnimationSpec = tween(1500, easing = EaseInOutCubic),
                    gradientAnimationDelay = 700,
                    drawStyle = DrawStyle.Stroke(width = 2.dp),
                )
            )
        },
        gridProperties = GridProperties(enabled = true),
        animationMode = AnimationMode.Together(delayBuilder = {
            it * 500L
        }),
        labelProperties = LabelProperties(
            textStyle = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.secondary
            ),
            enabled = true,
            padding = 2.dp,
            labels = labels,
            rotation = LabelProperties.Rotation(
                mode = LabelProperties.Rotation.Mode.Force,
                degree = 0f
            ),
        )
    )
}

private fun formatDate(dateString: String): String {
    val formatter = SimpleDateFormat("EEE'-'dd", Locale.getDefault())

    try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString)
            ?: throw Exception("Invalid or null date")
        return formatter.format(date)
    } catch (e: Exception) {
        e.printStackTrace()
        return "" // Handle the exception gracefully (e.g., return an empty string or a default value)
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticsGraphPreview() {
    val agentCommissions = listOf(
        AgentCommission("2024-12-20", 100.50),
        AgentCommission("2024-12-21", 130.50),
        AgentCommission("2024-12-22", 300.50),
        AgentCommission("2024-12-23", 230.50),
        AgentCommission("2024-12-24", 470.50),
    )

    StatisticsGraph(
        modifier = Modifier.height(250.dp),
        agentCommissions = agentCommissions
    )
}