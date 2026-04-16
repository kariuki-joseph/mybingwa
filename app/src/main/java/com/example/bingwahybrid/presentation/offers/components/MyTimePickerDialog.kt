package com.example.bingwahybrid.presentation.offers.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTimePickerDialog(
    initialTime: String?, // e.g. "02:00"
    onDismissRequest: () -> Unit,
    onTimeSelected: (String) -> Unit,
) {
    val parsedTime = remember(initialTime) {
        try {
            if (!initialTime.isNullOrBlank()) {
                val formatter = DateTimeFormatter.ofPattern("HH:mm")
                LocalTime.parse(initialTime, formatter)
            } else {
                LocalTime.now()
            }
        } catch (e: Exception) {
            LocalTime.now()
        }
    }

    val pickerState = rememberTimePickerState(
        initialHour = parsedTime.hour,
        initialMinute = parsedTime.minute,
    )

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(onClick = {
                val localTime = LocalTime.of(pickerState.hour, pickerState.minute)
                val formatted = localTime.format(DateTimeFormatter.ofPattern("HH:mm"))
                onTimeSelected(formatted)
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        },
        text = {
            TimePicker(
                state = pickerState,
                modifier = Modifier.scale(0.9f)
            )
        }
    )
}
