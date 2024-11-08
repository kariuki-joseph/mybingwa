package com.example.bingwahybrid.presentation.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bingwahybrid.presentation.dto.TransactionDTO
import com.example.bingwahybrid.presentation.ui.components.SingleLineTextField
import com.example.bingwahybrid.presentation.viewmodel.RescheduleViewModel
import com.example.bingwahybrid.domain.utils.SnackbarManager
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RescheduleBottomSheet(
    modifier: Modifier = Modifier,
    transactionDetails: TransactionDTO,
    onDismiss: () -> Unit,
    viewModel: RescheduleViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val calendar = Calendar.getInstance()
    val bottomSheetState = rememberBottomSheetScaffoldState()
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val sheetHeight = screenHeight * 2 / 3

    val offers by viewModel.offers.collectAsState()
    val selectedOffer by viewModel.selectedOffer.collectAsState()
    val dateTime by viewModel.dateTime.collectAsState()
    val autoRepeat by viewModel.autoRepeat.collectAsState()

    val intervalValue by viewModel.intervalValue.collectAsState()
    val intervalUnit by viewModel.intervalUnit.collectAsState()

    val repeatCount by viewModel.repeatCount.collectAsState()
    val repeatUnit by viewModel.repeatUnit.collectAsState()

    var offerExpanded by remember { mutableStateOf(false) }
    var intervalExpanded by remember { mutableStateOf(false) }
    var repeatCountIntervalExpanded by remember { mutableStateOf(false) }
    val rescheduleSuccess by viewModel.rescheduleSuccess.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    LaunchedEffect(transactionDetails) {
        viewModel.setTransactionDetails(transactionDetails)
    }

    LaunchedEffect(rescheduleSuccess){
        if(rescheduleSuccess){
            onDismiss()
        }
    }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let{
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbar()
        }
    }


    BottomSheetScaffold(
        scaffoldState = bottomSheetState,
        sheetPeekHeight = sheetHeight,
        sheetContent = {
            Column(
                modifier = modifier.padding(16.dp)
            ) {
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
                                    viewModel.selectOffer(offer)
                                    offerExpanded = false
                                },
                                text = { Text(text = offer.name) }
                            )
                        }
                    }
                }

                // Display USSD code and offer price if an offer is selected
                selectedOffer?.let { offer ->
                    Column(
                        modifier = Modifier.padding(start = 16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "USSD Code: ${offer.ussdCode}")
                        Text(text = "Price: Ksh. ${offer.price}")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Date and Time Picker in one line
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = SimpleDateFormat("EEE dd/MM/yyyy", Locale.getDefault()).format(
                            Date(
                                dateTime
                            )
                        ),
                        modifier = Modifier
                            .clickable {
                                DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->
                                        calendar.set(year, month, dayOfMonth)
                                        viewModel.setDateTime(calendar.timeInMillis)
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
                        text = SimpleDateFormat(
                            "h:mm a",
                            Locale.getDefault()
                        ).format(Date(dateTime)),
                        modifier = Modifier
                            .clickable {
                                TimePickerDialog(
                                    context,
                                    { _, hourOfDay, minute ->
                                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                                        calendar.set(Calendar.MINUTE, minute)
                                        viewModel.setDateTime(calendar.timeInMillis)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = autoRepeat,
                        onCheckedChange = { viewModel.setAutoRepeat(it) }
                    )
                    Text(text = "Auto-Repeat")
                }
                if (autoRepeat) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row {
                        Text(text = "Repeat every")
                        Spacer(modifier = Modifier.width(8.dp))
                        SingleLineTextField(
                            intervalValue = intervalValue.toString(),
                            onValueChange = { newValue -> viewModel.setIntervalValue(newValue) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box {
                            Text(
                                text = "${intervalUnit.name.lowercase().replaceFirstChar { it.uppercase() }}(s)",
                                modifier = Modifier
                                    .clickable { intervalExpanded = true }
                                    .padding(8.dp)
                            )
                            DropdownMenu(
                                expanded = intervalExpanded,
                                onDismissRequest = { intervalExpanded = false }
                            ) {
                                viewModel.repeatDurations.forEach { interval ->
                                    DropdownMenuItem(
                                        onClick = {
                                            viewModel.setIntervalUnit(interval)
                                            intervalExpanded = false
                                        },
                                        text = { Text(text = "${interval.name.lowercase().replaceFirstChar { it.uppercase() }}(s)") }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row {
                        Text(text = "for the next")
                        Spacer(modifier = Modifier.width(8.dp))
                        SingleLineTextField(
                            intervalValue = repeatCount.toString(),
                            onValueChange = { newValue -> viewModel.setRepeatCount(newValue) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box {
                            Text(
                                text = "${repeatUnit.name.lowercase().replaceFirstChar { it.uppercase() }}(s)",
                                modifier = Modifier
                                    .clickable { repeatCountIntervalExpanded = true }
                                    .padding(8.dp)
                            )
                            DropdownMenu(
                                expanded = repeatCountIntervalExpanded,
                                onDismissRequest = { repeatCountIntervalExpanded = false }
                            ) {
                                viewModel.repeatDurations.forEach { interval ->
                                    DropdownMenuItem(
                                        onClick = {
                                            viewModel.setRepeatUnit(interval)
                                            repeatCountIntervalExpanded = false
                                        },
                                        text = { Text(text = "${interval.name.lowercase().replaceFirstChar { it.uppercase() }}(s)") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(modifier = Modifier.fillMaxWidth(), onClick = {
                viewModel.rescheduleOffer()
            }) {
                Text(text = "Reschedule")
            }
        },
        sheetSwipeEnabled = true,
    ) {
        // Empty main content to allow bottom sheet to be displayed directly
    }
}