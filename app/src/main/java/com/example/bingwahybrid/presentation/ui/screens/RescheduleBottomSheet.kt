package com.example.bingwahybrid.presentation.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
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
    scaffoldState: BottomSheetScaffoldState,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val calendar = Calendar.getInstance()

    val offers by viewModel.offers.collectAsState()
    val selectedOffer by viewModel.selectedOffer.collectAsState()
    val dateTime by viewModel.dateTime.collectAsState()
    val autoRepeat by viewModel.autoRepeat.collectAsState()

    val repeatCount by viewModel.repeatCount.collectAsState()
    val repeatIntervalUnit by viewModel.repeatIntervalUnit.collectAsState()

    var offerExpanded by remember { mutableStateOf(false) }
    var repeatCountIntervalExpanded by remember { mutableStateOf(false) }
    val rescheduleSuccess by viewModel.rescheduleSuccess.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    LaunchedEffect(transactionDetails) {
        viewModel.setTransactionDetails(transactionDetails)
    }

    LaunchedEffect(rescheduleSuccess) {
        if (rescheduleSuccess) {
            onDismiss()
        }
    }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbar()
        }
    }


    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetContent = {
            Column(
                modifier = modifier.padding(16.dp)
            ) {
                // Offer Spinner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { offerExpanded = true }
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = selectedOffer?.name ?: "Select Offer",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Start
                        )
                        Icon(
                            imageVector = if (offerExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                            contentDescription = if (offerExpanded) "Collapse Dropdown" else "Expand Dropdown",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    DropdownMenu(
                        expanded = offerExpanded,
                        onDismissRequest = { offerExpanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        offers.forEach { offer ->
                            DropdownMenuItem(
                                onClick = {
                                    viewModel.selectOffer(offer)
                                    offerExpanded = false
                                },
                                text = {
                                    Text(
                                        text = offer.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                // Display USSD code and offer price if an offer is selected
                selectedOffer?.let { offer ->
                    Column(
                        modifier = modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    style = MaterialTheme.typography.bodyMedium.toSpanStyle().copy(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append("Ksh ${offer.price}")
                                }
                                append(" -> ")
                                withStyle(style = MaterialTheme.typography.bodySmall.toSpanStyle()) {
                                    append(offer.ussdCode)
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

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
                            .padding(vertical = 16.dp)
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
                    Text(text = "Auto-Repeat",
                        modifier = Modifier
                            .clickable { viewModel.setAutoRepeat(!autoRepeat) }
                    )
                }
                if (autoRepeat) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Repeat daily for the next ")
                        Spacer(modifier = Modifier.width(8.dp))
                        SingleLineTextField(
                            intervalValue = repeatCount,
                            onValueChange = { newValue -> viewModel.setRepeatCount(newValue) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box {
                            Text(
                                text = "${
                                    repeatIntervalUnit.name.lowercase()
                                        .replaceFirstChar { it.uppercase() }
                                }(s)",
                                modifier = Modifier
                                    .clickable { repeatCountIntervalExpanded = true }
                                    .padding(8.dp)
                            )
                            DropdownMenu(
                                expanded = repeatCountIntervalExpanded,
                                onDismissRequest = { repeatCountIntervalExpanded = false }
                            ) {
                                viewModel.repeatIntervals.forEach { interval ->
                                    DropdownMenuItem(
                                        onClick = {
                                            viewModel.setRepeatUnit(interval)
                                            repeatCountIntervalExpanded = false
                                        },
                                        text = {
                                            Text(
                                                text = "${
                                                    interval.name.lowercase()
                                                        .replaceFirstChar { it.uppercase() }
                                                }(s)"
                                            )
                                        }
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
        sheetPeekHeight = 500.dp
    ) {
        // Empty main content to allow bottom sheet to be displayed directly
    }
}