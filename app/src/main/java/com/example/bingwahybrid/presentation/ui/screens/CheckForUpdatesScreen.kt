package com.example.bingwahybrid.presentation.ui.screens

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.bingwahybrid.domain.model.UpdateState
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.viewmodel.CheckForUpdatesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckForUpdatesScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: CheckForUpdatesViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val updateState by viewModel.updateState.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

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
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            CheckForUpdatesScreenContent(
                updateState = updateState,
                onCheckUpdate = { viewModel.checkForUpdate() },
                onUpdate = { viewModel.installUpdate() }
            )
        }
    }

}

@Composable
fun CheckForUpdatesScreenContent(
    updateState: UpdateState,
    onCheckUpdate: () -> Unit,
    onUpdate: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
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

        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (updateState) {
                is UpdateState.UpdateRequired -> {
                    Text(
                        text = "Current: ${Constants.APP_VERSION}, ",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Latest : ${updateState.versionCode}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                is UpdateState.UpToDate -> {
                    Text(
                        text = "Your App is Up To Date",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                is UpdateState.Downloading -> {
                    Text(
                        text = "Downloading Update. Please wait",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                else -> {
                    Text("Check for new App versions")
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        CustomButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onUpdate,
            enabled = when (updateState) {
                is UpdateState.UpdateRequired -> {
                    true
                }

                else -> false
            }
        ) {
            Text(
                text = when (updateState) {
                    is UpdateState.Downloading -> {
                        "Downloading Updates ..."
                    }
                    is UpdateState.UpdateRequired -> {
                        val updateRequired = updateState as UpdateState.UpdateRequired
                        if (updateRequired.apkUrl.isBlank()) {
                            "Connect to Download"
                        } else {
                            "Install Updates"
                        }
                    }
                    else -> "Install Updates"
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold
                )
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
        onUpdate = {}
    )
}