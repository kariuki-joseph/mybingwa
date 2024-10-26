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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.ui.components.SingleLineTextField
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

data class Offer(val id: UUID, val name: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RescheduleBottomSheet(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val bottomSheetState = rememberBottomSheetScaffoldState()
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val sheetHeight = screenHeight * 2 / 3

    val offers by remember {
        mutableStateOf(
            listOf(
                Offer(UUID.randomUUID(), "Offer 1"), Offer(UUID.randomUUID(), "Offer 2")
            )
        )
    }

    var selectedOffer by remember { mutableStateOf<Offer?>(null) }
    var date by remember { mutableLongStateOf(calendar.timeInMillis) }
    var time by remember { mutableLongStateOf(calendar.timeInMillis) }
    var autoRepeat by remember { mutableStateOf(true) }
    var offerExpanded by remember { mutableStateOf(false) }
    var repeatInterval by remember { mutableStateOf("Minutes") }
    var intervalValue by remember { mutableStateOf("1") }

    BottomSheetScaffold(
        scaffoldState = bottomSheetState,
        sheetPeekHeight = sheetHeight,
        sheetContent = {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Offer Spinner
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(text = selectedOffer?.name ?: "Select Offer",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { offerExpanded = true }
                            .padding(16.dp))
                    DropdownMenu(expanded = offerExpanded,
                        onDismissRequest = { offerExpanded = false }) {
                        offers.forEach { offer ->
                            DropdownMenuItem(onClick = {
                                selectedOffer = offer
                                offerExpanded = false
                            }, text = { Text(text = offer.name) })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Date and Time Picker in one line
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = SimpleDateFormat("EEE dd/MM/yyyy", Locale.getDefault()).format(
                        Date(
                            date
                        )
                    ), modifier = Modifier
                        .clickable {
                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    calendar.set(year, month, dayOfMonth)
                                    date = calendar.timeInMillis
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                        .padding(16.dp))

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(time)),
                        modifier = Modifier
                            .clickable {
                                TimePickerDialog(
                                    context,
                                    { _, hourOfDay, minute ->
                                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                                        calendar.set(Calendar.MINUTE, minute)
                                        time = calendar.timeInMillis
                                    },
                                    calendar.get(Calendar.HOUR_OF_DAY),
                                    calendar.get(Calendar.MINUTE),
                                    false
                                ).show()
                            }
                            .padding(16.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Auto-Repeat Option
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = autoRepeat, onCheckedChange = { autoRepeat = it })
                    Text(text = "Auto-Repeat")
                }

                if (autoRepeat) {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Repeat Interval Selection
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Repeat every")
                        Spacer(modifier = Modifier.width(8.dp))
                        SingleLineTextField(
                            intervalValue = intervalValue,
                            onValueChange = { newValue -> intervalValue = newValue }
                        )

                        Spacer(modifier = Modifier.width(8.dp))
                        var intervalExpanded by remember { mutableStateOf(false) }
                        Box {
                            Text(text = repeatInterval,
                                modifier = Modifier
                                    .clickable { intervalExpanded = true }
                                    .padding(8.dp))
                            DropdownMenu(expanded = intervalExpanded,
                                onDismissRequest = { intervalExpanded = false }) {
                                listOf(
                                    "Minutes", "Hours", "Days", "Weeks", "Months"
                                ).forEach { interval ->
                                    DropdownMenuItem(onClick = {
                                        repeatInterval = interval
                                        intervalExpanded = false
                                    }, text = { Text(text = interval) })
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(modifier = Modifier.fillMaxWidth(), onClick = { onDismiss() }) {
                    Text(text = "Reschedule")
                }
            }
        },
        sheetSwipeEnabled = true,
    ) {
        // Empty main content to allow bottom sheet to be displayed directly
    }
}