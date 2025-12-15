package com.example.bingwahybrid.presentation.autorenewal.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.enums.RenewInterval
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.ui.components.SingleLineTextField
import com.example.bingwahybrid.presentation.viewmodel.AddAutoRenewTransactionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAutoRenewTransactionScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: AddAutoRenewTransactionViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val offers by viewModel.offers.collectAsState()
    val customerPhone by viewModel.customerPhone.collectAsState()
    val rescheduleSuccess by viewModel.rescheduleSuccess.collectAsState()
    val snackBarMessage by viewModel.snackBarMessage.collectAsState()

    LaunchedEffect(rescheduleSuccess) {
        if (rescheduleSuccess) {
            navController.popBackStack()
        }
    }

    LaunchedEffect(snackBarMessage) {
        snackBarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackBarMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reschedule Offer") },
                navigationIcon = {
                    IconButton(onClick = {
                        scope.launch {
                            withContext(Dispatchers.Main) {
                                navController.popBackStack()
                            }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            AddAutoRenewTransactionScreenContent(
                offers = offers,
                customerPhone = customerPhone,
                onCustomerPhoneChanged = { phone -> viewModel.onCustomerPhoneChanged(phone) },
                onReschedule = { offer, time ->
                    viewModel.scheduleTransaction(offer, time)
                },
                onAutoRenew = { renewCount, interval ->
                    viewModel.onAutoRenew(renewCount, interval)
                }
            )
        }
    }
}

@Composable
private fun AddAutoRenewTransactionScreenContent(
    offers: List<Offer>,
    customerPhone: String,
    onReschedule: (offer: Offer?, time: Long) -> Unit,
    onAutoRenew: (renewCount: Int, interval: RenewInterval) -> Unit,
    onCustomerPhoneChanged: (phone: String) -> Unit,
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val calendar = Calendar.getInstance()

    var offerExpanded by remember { mutableStateOf(false) }
    var repeatCountIntervalExpanded by remember { mutableStateOf(false) }

    var selectedOffer by remember { mutableStateOf<Offer?>(null) }
    var selectedDateMillis by remember { mutableLongStateOf(calendar.timeInMillis) }
    var selectedTimeMillis by remember { mutableLongStateOf(calendar.timeInMillis) }

    var selectedDateTime by remember {
        mutableLongStateOf(Calendar.getInstance().apply { add(Calendar.MINUTE, 1) }.timeInMillis)
    }
    var autoRenew by remember { mutableStateOf(true) }
    var renewCount by remember { mutableStateOf("") }

    val renewIntervals = listOf(
        RenewInterval.MINUTE,
        RenewInterval.HOUR,
        RenewInterval.DAY,
        RenewInterval.WEEK,
        RenewInterval.MONTH
    )

    var renewIntervalUnit by remember { mutableStateOf(RenewInterval.DAY) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
    ) {
        OutlinedTextField(
            value = customerPhone,
            onValueChange = { onCustomerPhoneChanged(it) },
            label = { Text("Customer Phone") },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable { offerExpanded = true }
            .background(MaterialTheme.colorScheme.surfaceContainer)) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp)
                    .padding(start = 8.dp, end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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
                    DropdownMenuItem(onClick = {
                        selectedOffer = offer
                        offerExpanded = false
                    }, text = {
                        Text(
                            text = offer.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    })
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        selectedOffer?.let { offer ->
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = buildAnnotatedString {
                    withStyle(
                        style = MaterialTheme.typography.labelSmall.toSpanStyle().copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        append("Ksh ${offer.price}")
                    }
                    append(" -> ")
                    withStyle(style = MaterialTheme.typography.bodySmall.toSpanStyle()) {
                        append(offer.ussdCode)
                    }
                })
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            TextButton(
                onClick = {
                    val dateCalendar = Calendar.getInstance()
                    dateCalendar.timeInMillis = selectedDateMillis
                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            dateCalendar.set(year, month, dayOfMonth)
                            selectedDateMillis = dateCalendar.timeInMillis
                            // Update selectedDateTime with the new date but keep the existing time
                            val combinedCalendar = Calendar.getInstance()
                            combinedCalendar.timeInMillis = selectedTimeMillis
                            combinedCalendar.set(Calendar.YEAR, year)
                            combinedCalendar.set(Calendar.MONTH, month)
                            combinedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                            selectedDateTime = combinedCalendar.timeInMillis

                        },
                        dateCalendar.get(Calendar.YEAR),
                        dateCalendar.get(Calendar.MONTH),
                        dateCalendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }
            ) {
                Text(
                    text = SimpleDateFormat("EEE dd/MM/yyyy", Locale.getDefault()).format(
                        Date(
                            selectedDateMillis
                        )
                    )
                )
            }
            Text(" at ")
            TextButton(
                onClick = {
                    val timeCalendar = Calendar.getInstance()
                    timeCalendar.timeInMillis = selectedTimeMillis

                    TimePickerDialog(
                        context,
                        { _, hourOfDay, minute ->
                            timeCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                            timeCalendar.set(Calendar.MINUTE, minute)
                            timeCalendar.set(Calendar.SECOND, 0)
                            timeCalendar.set(Calendar.MILLISECOND, 0)
                            selectedTimeMillis = timeCalendar.timeInMillis

                            // Update selectedDateTime with the new time but keep the existing date
                            val combinedCalendar = Calendar.getInstance()
                            combinedCalendar.timeInMillis = selectedDateMillis
                            combinedCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                            combinedCalendar.set(Calendar.MINUTE, minute)
                            selectedDateTime = combinedCalendar.timeInMillis
                        },
                        timeCalendar.get(Calendar.HOUR_OF_DAY),
                        timeCalendar.get(Calendar.MINUTE),
                        true
                    ).show()
                }
            ) {
                Text(
                    text = SimpleDateFormat(
                        "HH:mm 'Hrs'", Locale.getDefault()
                    ).format(Date(selectedTimeMillis))
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Checkbox(checked = autoRenew, onCheckedChange = { autoRenew = it })
            Text(text = "Auto-Renew",
                modifier = Modifier.clickable { autoRenew = !autoRenew })
        }
        if (autoRenew) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Renew daily for the next ")
                Spacer(modifier = Modifier.width(8.dp))
                SingleLineTextField(intervalValue = renewCount,
                    onValueChange = { newValue ->
                        renewCount = newValue
                        onAutoRenew(
                            if (newValue.isNotEmpty()) newValue.toInt() else 0,
                            renewIntervalUnit
                        )
                    })
                Spacer(modifier = Modifier.width(8.dp))
                Box {
                    Text(text = "${
                        renewIntervalUnit.name.lowercase()
                            .replaceFirstChar { it.uppercase() }
                    }(s)",
                        modifier = Modifier
                            .clickable { repeatCountIntervalExpanded = true }
                            .padding(8.dp))
                    DropdownMenu(expanded = repeatCountIntervalExpanded,
                        onDismissRequest = { repeatCountIntervalExpanded = false }) {
                        renewIntervals.forEach { interval ->
                            DropdownMenuItem(onClick = {
                                renewIntervalUnit = interval
                                repeatCountIntervalExpanded = false
                                onAutoRenew(renewCount.toIntOrNull() ?: 0, renewIntervalUnit)
                            }, text = {
                                Text(text = "${
                                    interval.name.lowercase()
                                        .replaceFirstChar { it.uppercase() }
                                }(s)")
                            })
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        CustomButton(modifier = Modifier.fillMaxWidth(), onClick = {
            onReschedule(selectedOffer, selectedDateTime)
        }) {
            Text(
                text = "Schedule",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }

    LaunchedEffect(selectedDateMillis, selectedTimeMillis) {
        val combinedCalendar = Calendar.getInstance()
        combinedCalendar.timeInMillis = selectedDateMillis
        val time = Calendar.getInstance()
        time.timeInMillis = selectedTimeMillis
        combinedCalendar.set(Calendar.HOUR_OF_DAY, time.get(Calendar.HOUR_OF_DAY))
        combinedCalendar.set(Calendar.MINUTE, time.get(Calendar.MINUTE))
        selectedDateTime = combinedCalendar.timeInMillis
    }
}

@Preview(showBackground = true)
@Composable
private fun AddAutoRenewTransactionScreenPreview() {
    val offers = listOf(
        Offer(
            id = UUID.randomUUID(),
            name = "2GB for 2 Hours",
            ussdCode = "*188*2*1*BH*1#",
            price = 30,
            type = OfferType.DATA
        )
    )

    AddAutoRenewTransactionScreenContent(
        offers = offers,
        customerPhone = "",
        onCustomerPhoneChanged = {},
        onReschedule = { _, _ -> },
        onAutoRenew = { _, _ -> },
    )
}