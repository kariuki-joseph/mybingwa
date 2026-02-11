package com.example.bingwahybrid.presentation.updates.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.updates.enums.UpdateState
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.updates.viewmodel.CheckForUpdatesViewModel
import kotlin.div

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckForUpdatesScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: CheckForUpdatesViewModel = hiltViewModel(),
) {
    val updateState by viewModel.updateState.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Check For Updates") },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            CheckForUpdatesScreenContent(
                updateState = updateState,
                uiMessage = uiMessage,
                onCheckUpdate = { viewModel.checkForUpdate() },
                onUpdate = { viewModel.installUpdate() }
            )
        }
    }

}

@Composable
fun CheckForUpdatesScreenContent(
    updateState: UpdateState,
    uiMessage: String?,
    onCheckUpdate: () -> Unit,
    onUpdate: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Top icon button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                modifier = Modifier.padding(12.dp),
                onClick = onCheckUpdate
            ) {
                Icon(
                    imageVector = Icons.Filled.Update,
                    contentDescription = "Check For Updates",
                    modifier = Modifier.size(54.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (updateState) {
                is UpdateState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Checking for updates...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                is UpdateState.UpdateRequired -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Update Available",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Current version: ${Constants.APP_VERSION}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = "Latest version: ${updateState.versionCode}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                is UpdateState.UpToDate -> {
                    Text(
                        text = "Your App is Up To Date",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                is UpdateState.Downloading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Downloading update…",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Linear progress bar at bottom, non-intrusive
                        LinearProgressIndicator(
                            progress = { (updateState.progress / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = ProgressIndicatorDefaults.linearColor,
                            trackColor = ProgressIndicatorDefaults.linearTrackColor,
                            strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${updateState.progress}%",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                is UpdateState.Installing -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Preparing to install...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                is UpdateState.Error -> {
                    Text(
                        text = updateState.message,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }

        // UI message (errors or info)
        if (!uiMessage.isNullOrBlank()) {
            Text(
                text = uiMessage,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
        }

        // Update button
        CustomButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onUpdate,
            enabled = when (updateState) {
                is UpdateState.UpdateRequired -> updateState.apkUrl.isNotBlank()
                else -> false
            }
        ) {
            Text(
                text = when (updateState) {
                    is UpdateState.Downloading -> "Downloading… ${updateState.progress}%"
                    is UpdateState.Installing -> "Preparing to install…"
                    else -> "Install Update"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview
@Composable
private fun CheckForUpdatesScreen() {
    val updateState = UpdateState.UpToDate
    CheckForUpdatesScreenContent(
        updateState = updateState,
        onCheckUpdate = {},
        uiMessage = null,
        onUpdate = {}
    )
}