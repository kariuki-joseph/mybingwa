package com.example.bingwahybrid.presentation.offers.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.enums.OfferSettingKey
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.domain.utils.formatTo12Hours
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.offers.viewmodel.OffersViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditOfferScreen(
    viewModel: OffersViewModel = hiltViewModel(),
    offerId: UUID? = null,
    navController: NavHostController? = null,
) {
    val scope = rememberCoroutineScope()
    val offerDetails by viewModel.offerDetails.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val editOfferSuccess by viewModel.editOfferSuccess.collectAsState()
    val addOfferSuccess by viewModel.addOfferSuccess.collectAsState()
    val isDeleting by viewModel.isDeleting.collectAsState()
    val deleteSuccess by viewModel.deleteSuccess.collectAsState()
    val isUpdate = offerId != null

    // Get the current offer type (either from editing or adding)
    val currentOfferType = if (isUpdate) {
        offerDetails.type
    } else {
        viewModel.getOfferTypeToAdd()
    }

    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState(
        initialHour = offerDetails.settings[OfferSettingKey.RESCHEDULE_TIME]?.let {
            LocalTime.parse(it, DateTimeFormatter.ofPattern("HH:mm")).hour
        } ?: 0,
        initialMinute = offerDetails.settings[OfferSettingKey.RESCHEDULE_TIME]?.let {
            LocalTime.parse(it, DateTimeFormatter.ofPattern("HH:mm")).minute
        } ?: 0
    )

    LaunchedEffect(offerId) {
        if (offerId != null) {
            viewModel.getOfferById(offerId)
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(editOfferSuccess, addOfferSuccess) {
        if (editOfferSuccess || addOfferSuccess) {
            withContext(Dispatchers.Main) {
                navController?.popBackStack()
            }
        }
    }

    LaunchedEffect(deleteSuccess) {
        if (deleteSuccess) {
            showDeleteConfirmationDialog = false
            viewModel.resetDeleteSuccess()
            navController?.popBackStack()
        }
    }

    LaunchedEffect(offerDetails.autoReschedule) {
        if (offerDetails.autoReschedule && offerDetails.settings[OfferSettingKey.RESCHEDULE_TIME] == null) {
            val currentSettings = offerDetails.settings.toMutableMap()
            currentSettings[OfferSettingKey.RESCHEDULE_TIME] = "00:00"
            viewModel.updateOfferDetails(
                offerDetails.copy(
                    settings = currentSettings
                )
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isUpdate) "Edit Offer" else "Create ${
                            currentOfferType.name.lowercase().capitalize()
                        } Offer"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        scope.launch {
                            withContext(Dispatchers.Main) {
                                navController?.popBackStack()
                            }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            OutlinedTextField(
                value = offerDetails.offerName,
                onValueChange = { viewModel.updateOfferDetails(offerDetails.copy(offerName = it)) },
                label = { Text("Offer Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = offerDetails.ussdCode,
                onValueChange = { viewModel.updateOfferDetails(offerDetails.copy(ussdCode = it)) },
                label = { Text("USSD Code e.g. *188*6*1*BH*1#") },
                keyboardOptions = KeyboardOptions.Default.copy(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = offerDetails.price,
                onValueChange = { viewModel.updateOfferDetails(offerDetails.copy(price = it)) },
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                label = { Text("Price e.g. 20") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Activate",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.clickable {
                        viewModel.updateOfferDetails(
                            offerDetails.copy(
                                isActive = !offerDetails.isActive
                            )
                        )
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = offerDetails.isActive,
                    onCheckedChange = {
                        viewModel.updateOfferDetails(
                            offerDetails.copy(
                                isActive = it
                            )
                        )
                    },
                    modifier = Modifier
                        .scale(.8f)
                )

            }

            // Show auto-reschedule section only for DATA offers
            if (currentOfferType == OfferType.DATA) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Already Recommended Policy",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Auto Reschedule",
                            modifier = Modifier.clickable {
                                viewModel.updateOfferDetails(
                                    offerDetails.copy(
                                        autoReschedule = !offerDetails.autoReschedule
                                    )
                                )
                            }
                        )
                        Switch(
                            checked = offerDetails.autoReschedule,
                            onCheckedChange = {
                                viewModel.updateOfferDetails(
                                    offerDetails.copy(
                                        autoReschedule = it
                                    )
                                )
                            },
                            modifier = Modifier.scale(.8f)
                        )
                    }

                    if (offerDetails.autoReschedule) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Retry tomorrow at",
                                style = MaterialTheme.typography.bodySmall
                            )
                            TextButton(
                                onClick = { showTimePickerDialog = true }
                            ) {
                                Text(
                                    text = formatTo12Hours(offerDetails.settings[OfferSettingKey.RESCHEDULE_TIME]),
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (isUpdate) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = {
                        showDeleteConfirmationDialog = true
                    }) {
                        Text(
                            text = "Delete Offer?",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.ExtraLight
                            )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            CustomButton(
                primary = true,
                onClick = { if (isUpdate) viewModel.updateOffer() else viewModel.saveOffer() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (isUpdate) "Update" else "Create",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            if (showTimePickerDialog) {
                AlertDialog(
                    onDismissRequest = { showTimePickerDialog = false },
                    title = { Text("Select Reschedule Time") },
                    text = {
                        TimePicker(
                            state = timePickerState,
                            layoutType = TimePickerLayoutType.Vertical
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val time =
                                    LocalTime.of(timePickerState.hour, timePickerState.minute)
                                val currentSettings = offerDetails.settings.toMutableMap()
                                currentSettings[OfferSettingKey.RESCHEDULE_TIME] =
                                    time.format(DateTimeFormatter.ofPattern("HH:mm"))
                                viewModel.updateOfferDetails(
                                    offerDetails.copy(
                                        settings = currentSettings
                                    )
                                )
                                showTimePickerDialog = false
                            }
                        ) {
                            Text("Confirm")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showTimePickerDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            DeleteOfferConfirmationDialog(
                showDialog = showDeleteConfirmationDialog,
                isDeleting = isDeleting,
                onDismiss = {
                    showDeleteConfirmationDialog = false
                },
                onConfirm = {
                    viewModel.deleteOffer()
                }
            )
        }
    }
}

@Composable
fun DeleteOfferConfirmationDialog(
    showDialog: Boolean,
    isDeleting: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = "Confirm Delete")
            },
            text = {
                Text(text = "Are you sure you want to delete this offer?")
            },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(text = "Delete")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}