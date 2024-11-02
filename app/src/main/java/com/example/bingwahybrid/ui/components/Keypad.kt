package com.example.bingwahybrid.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.ui.theme.backgroundLight


@Composable
fun Keypad(onNumberClick: (String) -> Unit, onDeleteClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        for (row in listOf("123", "456", "789", " 0D")) {
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                for (char in row) {
                    if (char == ' ') {
                        Spacer(modifier = Modifier
                            .size(64.dp)
                            .padding(8.dp))
                    } else {
                        Button(
                            onClick = {
                                if (char == 'D') onDeleteClick() else onNumberClick(char.toString())
                            },
                            modifier = Modifier
                                .padding(8.dp)
                                .size(width = 80.dp, height = 80.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = backgroundLight,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            if (char == 'D') {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Text(
                                    text = char.toString(),
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun KeypadPreview() {
    Keypad(onNumberClick = {}, onDeleteClick = {})

}
