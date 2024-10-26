import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

data class Offer(val id: UUID, val name: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RescheduleScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val bottomSheetState = rememberBottomSheetScaffoldState()

    val offers by remember {
        mutableStateOf(
            listOf(
                Offer(UUID.randomUUID(), "Offer 1"),
                Offer(UUID.randomUUID(), "Offer 2")
            )
        )
    }
    var selectedOffer by remember { mutableStateOf<Offer?>(null) }
    var date by remember { mutableStateOf(calendar.timeInMillis) }
    var time by remember { mutableStateOf(calendar.timeInMillis) }
    var autoRepeat by remember { mutableStateOf(true) }
    var offerExpanded by remember { mutableStateOf(false) }
    var repeatInterval by remember { mutableStateOf("Minutes") }
    var intervalValue by remember { mutableStateOf("1") }

    BottomSheetScaffold(
        scaffoldState = bottomSheetState,
        sheetContent = {
            Column(modifier = Modifier.padding(16.dp)) {
                // Offer Spinner
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = selectedOffer?.name ?: "Select Offer",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { offerExpanded = true }
                            .padding(16.dp)
                    )
                    DropdownMenu(
                        expanded = offerExpanded,
                        onDismissRequest = { offerExpanded = false }
                    ) {
                        offers.forEach { offer ->
                            DropdownMenuItem(
                                onClick = {
                                    selectedOffer = offer
                                    offerExpanded = false
                                },
                                text = { Text(text = offer.name) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Date and Time Picker in one line
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = SimpleDateFormat("EEE dd/MM/yyyy", Locale.getDefault()).format(Date(date)),
                        modifier = Modifier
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
                            .padding(16.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(time)),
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
                            .padding(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Auto-Repeat Option
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = autoRepeat,
                        onCheckedChange = { autoRepeat = it }
                    )
                    Text(text = "Auto-Repeat")
                }

                if (autoRepeat) {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Repeat Interval Selection
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Repeat every")
                        Spacer(modifier = Modifier.width(8.dp))
                        TextField(
                            value = intervalValue,
                            onValueChange = { value ->
                                intervalValue = value.filter { it.isDigit() }
                            },
                            modifier = Modifier.width(60.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        var intervalExpanded by remember { mutableStateOf(false) }
                        Box {
                            Text(
                                text = repeatInterval,
                                modifier = Modifier
                                    .clickable { intervalExpanded = true }
                                    .padding(8.dp)
                            )
                            DropdownMenu(
                                expanded = intervalExpanded,
                                onDismissRequest = { intervalExpanded = false }
                            ) {
                                listOf("Minutes", "Hours", "Days", "Weeks", "Months").forEach { interval ->
                                    DropdownMenuItem(
                                        onClick = {
                                            repeatInterval = interval
                                            intervalExpanded = false
                                        },
                                        text = { Text(text = interval) }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Reschedule Button
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { /* Logic to reschedule the offer */ }) {
                    Text(text = "Reschedule")
                }
            }
        }
    ) {
        // Empty main content to allow bottom sheet to be displayed directly
    }
}

@Preview(showBackground = true)
@Composable
fun RescheduleScreenPreview() {
    RescheduleScreen()
}