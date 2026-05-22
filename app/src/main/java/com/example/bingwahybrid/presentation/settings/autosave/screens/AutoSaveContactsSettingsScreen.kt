package com.example.bingwahybrid.presentation.settings.autosave.screens

import android.app.Activity
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.settings.autosave.components.handleAutoSaveContactsToggle
import com.example.bingwahybrid.presentation.settings.autosave.viewmodel.AutoSaveContactsViewModel
import com.example.bingwahybrid.presentation.ui.components.CustomButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoSaveContactsSettingsScreen(
    navController: NavHostController,
    viewModel: AutoSaveContactsViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val activity = context as? Activity

    val isAutoSaveEnabled by viewModel.isAutoSaveEnabled.collectAsState()
    val suffix by viewModel.autoSaveContactsSuffix.collectAsState()
    val snackBarMessage by viewModel.snackBarMessage.collectAsState()
    val isPhonebookRefreshRunning by viewModel.isPhonebookRefreshRunning.collectAsState()
    var suffixInput by remember { mutableStateOf(suffix) }
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(suffix) {
        suffixInput = suffix
    }

    LaunchedEffect(snackBarMessage) {
        snackBarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    val permissionsLauncher: ManagedActivityResultLauncher<Array<String>, Map<String, @JvmSuppressWildcards Boolean>> =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val granted = permissions.values.all { it }
            if (granted) {
                viewModel.updateAutoSaveEnabled(true)
                SnackbarManager.showMessage(scope, "Contacts auto-save enabled")
            } else {
                SnackbarManager.showMessage(scope, "Permission denied")
            }
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Route.AutoSaveContactsSettings.title) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Box {
                        Row(
                            modifier = Modifier.padding(end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (isPhonebookRefreshRunning) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp,
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = { navController.navigate(Route.Customers.search()) },
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = "Search contacts")
                                }
                            }
                            IconButton(
                                onClick = { menuExpanded = true },
                                enabled = !isPhonebookRefreshRunning,
                            ) {
                                Icon(Icons.Filled.MoreVert, contentDescription = "More")
                            }
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Refresh") },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.refreshPhonebookContacts()
                                },
                                enabled = !isPhonebookRefreshRunning,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                },
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Auto-Save Contacts")
                    Text(
                        text = "Automatically save customers to contacts",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Switch(
                    checked = isAutoSaveEnabled,
                    onCheckedChange = { enabled ->
                        handleAutoSaveContactsToggle(
                            isChecked = enabled,
                            activity = activity,
                            permissionsLauncher = permissionsLauncher,
                            updateSetting = { _, isChecked ->
                                viewModel.updateAutoSaveEnabled(isChecked)
                            }
                        )
                    },
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            Text(
                text = "Contact Suffix",
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = suffixInput,
                onValueChange = { suffixInput = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("e.g. Jane Doe ${suffixInput.ifEmpty { "Bingwa" }}") },
                placeholder = { Text("Bingwa") },
                singleLine = true,
                enabled = isAutoSaveEnabled,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                )
            )

            CustomButton(
                onClick = {
                    viewModel.saveAutoSaveContactsSuffix(suffixInput)
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 0.dp, end = 0.dp, bottom = 0.dp),
                enabled = isAutoSaveEnabled
            ) {
                Text("Update")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AutoSaveContactsSettingsScreenContent(
    isAutoSaveEnabled: Boolean,
    suffixInput: String,
    onSuffixChange: (String) -> Unit,
    onToggleAutoSave: (Boolean) -> Unit,
    onSave: () -> Unit,
    onBackPressed: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Auto-Save Contacts Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Auto-Save Contacts")
                    Text(
                        text = "Automatically save customers to contacts",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Switch(
                    checked = isAutoSaveEnabled,
                    onCheckedChange = onToggleAutoSave,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            Text(
                text = "Contact Suffix",
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = suffixInput,
                onValueChange = onSuffixChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("e.g. Jane Doe ${suffixInput.ifEmpty { "Bingwa" }}") },
                placeholder = { Text("Bingwa") },
                singleLine = true,
                enabled = isAutoSaveEnabled,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                )
            )

            CustomButton(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 0.dp, end = 0.dp, bottom = 0.dp),
                enabled = isAutoSaveEnabled
            ) {
                Text("Update")
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun AutoSaveContactsSettingsScreenPreview() {
    MaterialTheme {
        AutoSaveContactsSettingsScreenContent(
            isAutoSaveEnabled = true,
            suffixInput = "Bingwa",
            onSuffixChange = {},
            onToggleAutoSave = {},
            onSave = {},
            onBackPressed = {}
        )
    }
}

@Preview(showBackground = true, name = "Auto-Save Disabled")
@Composable
fun AutoSaveContactsSettingsScreenDisabledPreview() {
    MaterialTheme {
        AutoSaveContactsSettingsScreenContent(
            isAutoSaveEnabled = false,
            suffixInput = "Bingwa",
            onSuffixChange = {},
            onToggleAutoSave = {},
            onSave = {},
            onBackPressed = {}
        )
    }
}