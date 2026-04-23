package com.example.bingwahybrid.presentation.settings.general.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.offers.viewmodel.OfferSettingsViewModel
import com.example.bingwahybrid.presentation.settings.autosave.components.handleAutoSaveContactsToggle
import com.example.bingwahybrid.presentation.settings.general.components.DeactivateStrictModeOffersDialog
import com.example.bingwahybrid.presentation.ui.components.ProfileScreenContent
import com.example.bingwahybrid.presentation.settings.general.viewmodel.SettingsViewModel
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: SettingsViewModel = hiltViewModel(),
    offerSettingsViewModel: OfferSettingsViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val agent by viewModel.agent.collectAsState()
    val snackBarMessage by viewModel.snackBarMessage.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val processingMode by viewModel.processingMode.collectAsState()
    val engageBotActive by viewModel.engageBotActive.collectAsState()
    var isAccessibilityServiceEnabled by remember { mutableStateOf(false) }
    val showDeactivateStrictModeOffersDialog by viewModel.showDeactivateStrictModeOffersDialog.collectAsState()

    val context = LocalContext.current
    val activity = context as? Activity

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.all { it }
        if (granted) {
            viewModel.updateSetting(AppSetting.AUTO_SAVE_CONTACTS, true)
            SnackbarManager.showMessage(scope, "Contacts auto-save enabled")
        } else {
            SnackbarManager.showMessage(scope, "Permission denied")
        }
    }


    LaunchedEffect(snackBarMessage) {
        snackBarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.checkAccessibilityActiveStatus()
        viewModel.accessibilityStatusFlow.collectLatest { isActive ->
            isAccessibilityServiceEnabled = isActive
        }
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Settings") },
            navigationIcon = {
                IconButton(onClick = {
                    navController.popBackStack()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )
    }) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            agent?.let {
                ProfileScreenContent(
                    agent = it,
                    onEditProfile = {
                        navController.navigate(Route.EditProfile.name)
                    },
                )
            }

            SettingsScreenContent(
                settings = settings,
                onSettingChange = remember {
                    { setting, isChecked ->
                        when (setting) {
                            AppSetting.AUTO_SAVE_CONTACTS -> {
                                handleAutoSaveContactsToggle(
                                    isChecked = isChecked,
                                    activity = activity,
                                    permissionsLauncher = permissionsLauncher,
                                    updateSetting = viewModel::updateSetting
                                )
                            }

                            else -> {
                                viewModel.updateSetting(setting, isChecked)
                            }
                        }
                    }
                },
                processingMode = processingMode,
                onProcessingModeChanged = remember {
                    { mode ->
                        if (mode == ProcessingMode.ADVANCED && !isAccessibilityServiceEnabled) {
                            navController.navigate(Route.AccessibilityInfo.name)
                        } else {
                            viewModel.setProcessingMode(mode)
                        }
                    }
                },
                engageBotActive = engageBotActive,
                onEngageBotActiveChanged = remember {
                    { isActive ->
                        viewModel.toggleEngageBotActive(isActive)
                    }
                },
                onOpenBlackList = {
                    navController.navigate(Route.BlackList.name)
                },
                openAuthorizedSenders = {
                    navController.navigate(Route.AuthorizedSenders.name)
                },
                onOpenAutoSaveContactsSettings = {
                    navController.navigate(Route.AutoSaveContactsSettings.name)
                }
            )

        }
    }

    if (showDeactivateStrictModeOffersDialog) {
        DeactivateStrictModeOffersDialog(
            onDismiss = {
                viewModel.onDismissDeactivateStrictMode()
            },
            onConfirm = {
                offerSettingsViewModel.deactivateStrictModeForAllOffers()
                viewModel.hideDeactivateStrictModeOffersDialog()
            }
        )
    }
}

@Composable
fun SettingsScreenContent(
    settings: Map<AppSetting, Boolean>,
    onSettingChange: (AppSetting, Boolean) -> Unit,
    processingMode: ProcessingMode,
    onProcessingModeChanged: (ProcessingMode) -> Unit,
    engageBotActive: Boolean,
    onEngageBotActiveChanged: (Boolean) -> Unit,
    onOpenBlackList: () -> Unit = {},
    openAuthorizedSenders: () -> Unit = {},
    onOpenAutoSaveContactsSettings: () -> Unit = {},
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        SectionTitle("SIM Setup")
        Text(
            text = "SIM to receive payments",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        SettingItem {
            SwitchSettingItem(
                setting = AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1,
                title = "SIM 1",
                isChecked = settings[AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1] ?: false,
                onCheckedChange = onSettingChange,
                icon = { Icon(Icons.Outlined.SimCard, contentDescription = "SIM") }
            )
        }

        SettingItem {
            SwitchSettingItem(
                setting = AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2,
                title = "SIM 2",
                isChecked = settings[AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2] ?: false,
                onCheckedChange = onSettingChange,
                icon = { Icon(Icons.Outlined.SimCard, contentDescription = "SIM") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Bingwa SIM (To run USSDs)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        SettingItem {
            SwitchSettingItem(
                setting = AppSetting.DIAL_USSD_VIA_SIM_1,
                title = "SIM 1",
                isChecked = settings[AppSetting.DIAL_USSD_VIA_SIM_1] ?: false,
                onCheckedChange = onSettingChange,
                icon = { Icon(Icons.Outlined.SimCard, contentDescription = "SIM") }
            )
        }
        SettingItem {
            SwitchSettingItem(
                setting = AppSetting.DIAL_USSD_VIA_SIM_2,
                title = "SIM 2",
                isChecked = settings[AppSetting.DIAL_USSD_VIA_SIM_2] ?: false,
                onCheckedChange = onSettingChange,
                icon = { Icon(Icons.Outlined.SimCard, contentDescription = "SIM") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Send Auto-Replies Using",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        SettingItem {
            SwitchSettingItem(
                setting = AppSetting.SEND_SMS_VIA_SIM_1,
                title = "SIM 1",
                isChecked = settings[AppSetting.SEND_SMS_VIA_SIM_1] ?: false,
                onCheckedChange = onSettingChange,
                icon = { Icon(Icons.Outlined.SimCard, contentDescription = "SIM") }
            )
        }
        SettingItem {
            SwitchSettingItem(
                setting = AppSetting.SEND_SMS_VIA_SIM_2,
                title = "SIM 2",
                isChecked = settings[AppSetting.SEND_SMS_VIA_SIM_2] ?: false,
                onCheckedChange = onSettingChange,
                icon = { Icon(Icons.Outlined.SimCard, contentDescription = "SIM") }
            )
        }


        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle("Message Processing")
        SettingItem {
            SwitchSettingItem(
                setting = AppSetting.PROCESS_MPESA_MESSAGES,
                title = "Process M-Pesa Messages",
                isChecked = settings[AppSetting.PROCESS_MPESA_MESSAGES] ?: false,
                onCheckedChange = onSettingChange
            )
        }

        SettingItem {
            SwitchSettingItem(
                setting = AppSetting.PROCESS_TILL_MESSAGES,
                title = "Process Till Messages",
                isChecked = settings[AppSetting.PROCESS_TILL_MESSAGES] ?: false,
                onCheckedChange = onSettingChange
            )
        }

        SettingItem {
            SwitchSettingItem(
                setting = AppSetting.PROCESS_PAY_BILL_MESSAGES,
                title = "Process PayBill Messages",
                isChecked = settings[AppSetting.PROCESS_PAY_BILL_MESSAGES] ?: false,
                onCheckedChange = onSettingChange
            )
        }

        SettingItem {
            SwitchSettingItem(
                setting = AppSetting.PROCESS_SITE_LINK_MESSAGES,
                title = "Process SiteLink Messages",
                isChecked = settings[AppSetting.PROCESS_SITE_LINK_MESSAGES] ?: false,
                onCheckedChange = onSettingChange
            )
        }
        SettingItem {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { openAuthorizedSenders() }
                    .padding(vertical = 4.dp, horizontal = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Authorized Senders",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Text(
                            text = "Messages from these senders will be processed too",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = "Authorized Senders",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle("My Customers")
        SettingItem {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenAutoSaveContactsSettings() }
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = "Auto-Save Contacts",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Customize how customer contacts are saved",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Switch(
                    checked = settings[AppSetting.AUTO_SAVE_CONTACTS] ?: false,
                    onCheckedChange = { enabled ->
                        onSettingChange(AppSetting.AUTO_SAVE_CONTACTS, enabled)
                    },
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .scale(.8f)
                )
            }
        }
        SettingItem {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenBlackList() }
                    .padding(vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "BlackList",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Blacklisted customers will not be recommended offers",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = "BlackList",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle("Hybrid Portal")
        SettingItem {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Hybrid Portal",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "View and manage transactions remotely",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Switch(
                    checked = settings[AppSetting.HYBRID_PORTAL_ACTIVE] ?: false,
                    onCheckedChange = { onSettingChange(AppSetting.HYBRID_PORTAL_ACTIVE, it) },
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .scale(.8f),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle("Customer Tools")
        SettingItem {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "EngageBot",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Engage your customers on already recommended offers",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Switch(
                    checked = engageBotActive,
                    onCheckedChange = onEngageBotActiveChanged,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .scale(.8f),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        SectionTitle("Processing Mode")
        Column(modifier = Modifier.fillMaxWidth()) {
            ProcessingModeItem(
                title = "Express Mode",
                description = "Processes USSDs that can be completed in one request",
                isSelected = processingMode == ProcessingMode.EXPRESS,
                onSelect = { onProcessingModeChanged(ProcessingMode.EXPRESS) }
            )
            ProcessingModeItem(
                title = "Advanced Mode",
                description = "Processes USSDs that require multiple steps to complete",
                isSelected = processingMode == ProcessingMode.ADVANCED,
                onSelect = { onProcessingModeChanged(ProcessingMode.ADVANCED) }
            )

        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall.copy(
            color = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.padding(bottom = 16.dp)
    )
}

@Composable
fun SettingItem(
    content: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .padding(vertical = 2.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
    }
}


@Composable
fun ProcessingModeItem(
    title: String,
    description: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onSelect
        )
        Column(
            modifier = Modifier
                .padding(start = 8.dp)
                .clickable { onSelect() }
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun SwitchSettingItem(
    setting: AppSetting,
    title: String,
    isChecked: Boolean,
    onCheckedChange: (AppSetting, Boolean) -> Unit,
    icon: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.let { it() }
        Text(
            text = title,
            modifier = Modifier
                .weight(1f),
            style = MaterialTheme.typography.bodyMedium
        )
        Switch(
            checked = isChecked,
            onCheckedChange = { onCheckedChange(setting, it) },
            modifier = Modifier
                .scale(.8f),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    val settings = mapOf<AppSetting, Boolean>()
    SettingsScreenContent(
        settings = settings,
        onSettingChange = { _, _ -> },
        processingMode = ProcessingMode.EXPRESS,
        onProcessingModeChanged = {},
        engageBotActive = false,
        onEngageBotActiveChanged = {},
        onOpenBlackList = {},
        openAuthorizedSenders = {},
        onOpenAutoSaveContactsSettings = {}
    )
}