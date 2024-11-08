package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun StatisticsBox(label: String, value: String) {
    Box(
        modifier = Modifier
            .width(150.dp)
            .height(54.dp)
            .background(MaterialTheme.colorScheme.inversePrimary, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = TextStyle(fontWeight = FontWeight.Bold))
            Text(text = label)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatisticsBoxPreview() {
    StatisticsBox(label = "Total Spent", value = "$1000")
}