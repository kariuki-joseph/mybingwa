package com.onebingwa.app.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.presentation.theme.SafaricomGreenSoft

@Composable
fun SettingsScreen(
    onOpenAccessibilityGuide: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val useSim2 by viewModel.useSim2.collectAsState()
    val processMpesa by viewModel.processMpesa.collectAsState()
    val processTill by viewModel.processTill.collectAsState()
    val processPaybill by viewModel.processPaybill.collectAsState()
    val receiveFromSim1 by viewModel.receiveFromSim1.collectAsState()
    val receiveFromSim2 by viewModel.receiveFromSim2.collectAsState()
    val processingMode by viewModel.processingMode.collectAsState()
    val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsState()
    val needsAccessibilityGuide by viewModel.needsAccessibilityGuide.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.load()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(needsAccessibilityGuide) {
        if (needsAccessibilityGuide) {
            viewModel.consumeAccessibilityGuide()
            onOpenAccessibilityGuide()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(20.dp))

        SettingsSection(
            title = "Messages to process",
            subtitle = "Choose which payment SMS types the app should handle.",
        ) {
            SettingCheckboxRow(
                title = "Mpesa Messages",
                checked = processMpesa,
                onCheckedChange = viewModel::setProcessMpesa,
            )
            SettingCheckboxRow(
                title = "Till Messages",
                checked = processTill,
                onCheckedChange = viewModel::setProcessTill,
            )
            SettingCheckboxRow(
                title = "Paybill Messages",
                checked = processPaybill,
                onCheckedChange = viewModel::setProcessPaybill,
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        SettingsSection(
            title = "Receive Payments From",
            subtitle = "Allow payment SMS from these SIM slots.",
        ) {
            SettingCheckboxRow(
                title = "Sim1",
                checked = receiveFromSim1,
                onCheckedChange = viewModel::setReceiveFromSim1,
            )
            SettingCheckboxRow(
                title = "Sim2",
                checked = receiveFromSim2,
                onCheckedChange = viewModel::setReceiveFromSim2,
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        SettingsSection(
            title = "USSD SIM",
            subtitle = "Choose which SIM card runs USSD dialing.",
        ) {
            SettingOptionRow(
                title = "SIM 1",
                selected = !useSim2,
                icon = Icons.Outlined.SimCard,
                onClick = { viewModel.selectUssdSim(1) },
            )
            SettingOptionRow(
                title = "SIM 2",
                selected = useSim2,
                icon = Icons.Outlined.SimCard,
                onClick = { viewModel.selectUssdSim(2) },
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        SettingsSection(
            title = "Processing Mode",
            subtitle = "Express handles single-step USSD. Advanced unlocks multi-step flows and needs Accessibility.",
        ) {
            SettingOptionRow(
                title = "Express Mode",
                subtitle = "Single-request USSD processing",
                selected = processingMode == ProcessingMode.EXPRESS,
                icon = Icons.Outlined.Bolt,
                onClick = { viewModel.selectProcessingMode(ProcessingMode.EXPRESS) },
            )
            SettingOptionRow(
                title = "Advanced Mode",
                subtitle = if (isAccessibilityEnabled) {
                    "Accessibility enabled"
                } else {
                    "Requires Accessibility service"
                },
                selected = processingMode == ProcessingMode.ADVANCED,
                icon = Icons.Outlined.Tune,
                onClick = { viewModel.selectProcessingMode(ProcessingMode.ADVANCED) },
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        SnackbarHost(hostState = snackbarHostState)
    }
}

@Composable
private fun SettingsSection(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(16.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(18.dp),
            )
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        content = { content() },
    )
}

@Composable
private fun SettingCheckboxRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (checked) SafaricomGreenSoft else MaterialTheme.colorScheme.surface)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}

@Composable
private fun SettingOptionRow(
    title: String,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    subtitle: String? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) SafaricomGreenSoft else MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(28.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}
