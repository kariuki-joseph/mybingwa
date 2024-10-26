package com.example.bingwahybrid.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.ui.viewmodel.RescheduleViewModel
import java.util.Calendar
import java.util.Date

@Composable
fun RescheduleScreen(
    navController: NavHostController,
    viewModel: RescheduleViewModel = hiltViewModel()
) {
    val offers by viewModel.offers.collectAsState()
    val selectedOffer by viewModel.selectedOffer.collectAsState()
    val dateTime by viewModel.dateTime.collectAsState()
    val autoRepeat by viewModel.autoRepeat.collectAsState()

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    Column(modifier = Modifier.padding(16.dp)) {
        // com.example.bingwahybrid.ui.screens.Offer Spinner
        var expanded by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = selectedOffer?.name ?: "Select com.example.bingwahybrid.ui.screens.Offer",
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true }
                    .padding(16.dp)
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                offers.forEach { offer ->
                    DropdownMenuItem(
                        text = { Text(text = offer.name) },
                        onClick = {
                            viewModel.selectOffer(offer)
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Date and Time Picker
        Button(onClick = {
            DatePickerDialog(context, { _, year, month, dayOfMonth ->
                TimePickerDialog(context, { _, hourOfDay, minute ->
                    calendar.set(year, month, dayOfMonth, hourOfDay, minute)
                    viewModel.setDateTime(calendar.timeInMillis)
                }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }) {
            Text(text = dateTime?.let { Date(it).toString() } ?: "Select Date and Time")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Auto-Repeat Option
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = autoRepeat,
                onCheckedChange = { viewModel.setAutoRepeat(it) }
            )
            Text(text = "Auto-Repeat")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reschedule Button
        Button(onClick = { viewModel.rescheduleOffer() }) {
            Text(text = "Reschedule com.example.bingwahybrid.ui.screens.Offer")
        }
    }
}