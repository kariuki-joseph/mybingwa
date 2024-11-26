package com.example.bingwahybrid.presentation.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.model.SiteLink
import com.example.bingwahybrid.domain.model.SiteLinkAccountType
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.ui.components.RequestSiteLinkBottomSheet
import com.example.bingwahybrid.presentation.viewmodel.SiteLinkViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteLinkScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    viewModel: SiteLinkViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()
    val siteLink by viewModel.siteLink.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val siteLinkGenerationSuccess by viewModel.siteLinkGenerationSuccess.collectAsState()

    val siteName by viewModel.siteName.collectAsState()
    val accountNumber by viewModel.accountNumber.collectAsState()

    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    )

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            SnackbarManager.showMessage(scope, it)
            delay(2000)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            SnackbarManager.showMessage(scope, it)
            delay(2000)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(siteLinkGenerationSuccess) {
        if (siteLinkGenerationSuccess) {
            if (scaffoldState.bottomSheetState.isVisible) {
                scaffoldState.bottomSheetState.hide()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!scaffoldState.bottomSheetState.isVisible) {
            scaffoldState.bottomSheetState.show()
        }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Site Link") }, navigationIcon = {
            IconButton(onClick = { navController?.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        })
    }) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (siteLink == null) {
                Text(
                    text = "Receive orders from your customers using Bingwa SiteLink",
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(8.dp))
                CustomButton(
                    primary = false,
                    modifier = Modifier.align(
                        Alignment.End
                    ),
                    onClick = {
                        scope.launch {
                            if (!scaffoldState.bottomSheetState.isVisible) {
                                scaffoldState.bottomSheetState.expand()
                            }
                        }
                    },
                ) {
                    Text("Get Started")
                }
            }

            siteLink?.let { siteLink ->
                SiteLinkScreenContent(
                    siteLink = siteLink
                )
            }
        }

        RequestSiteLinkBottomSheet(
            scaffoldState = scaffoldState,
            isLoading = isLoading,
            siteName = siteName,
            accountNumber = accountNumber,
            onSiteNameChanged = { name -> viewModel.onSiteNameChanged(name) },
            onAccountNumberChanged = { acc -> viewModel.onAccountNumberChanged(acc) },
            onAccountTypeChanged = { acc -> viewModel.onAccountTypeChanged(acc) },
            onRequestSiteLink = { viewModel.requestSiteLink() },
        )
    }
}

@Composable
fun SiteLinkScreenContent(
    siteLink: SiteLink,
) {
    val context = LocalContext.current

    Column {
        Spacer(modifier = Modifier.height(8.dp))
        Column {
            Text(
                text = siteLink.name,
                style = MaterialTheme.typography.bodyLarge
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = siteLink.url,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline
                    )
                )
                Spacer(modifier = Modifier.padding(start = 16.dp))
                IconButton(
                    onClick = { openCustomShareSheet(context, siteLink.url) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

fun openCustomShareSheet(context: Context, link: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, link)
    }

    val clipboardIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, link)
        putExtra(Intent.EXTRA_TITLE, "Copy to Clipboard")
    }

    val chooserIntent = Intent.createChooser(shareIntent, "Share via")
    chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(clipboardIntent))

    context.startActivity(chooserIntent)
}


@Preview(showBackground = true)
@Composable
private fun SiteLinkScreenPreview() {
    val siteLink = SiteLink(
        name = "Mwirigi Enterprises",
        url = "https://bingwa.co.ke/sites/f4d3a72b",
        accountType = SiteLinkAccountType.TILL,
        accountNumber = "1287",
    )
    SiteLinkScreenContent(
        siteLink = siteLink
    )
}