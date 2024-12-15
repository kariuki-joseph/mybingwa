package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.model.SiteLinkAccountType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestSiteLinkBottomSheet(
    scaffoldState: BottomSheetScaffoldState,
    isLoading: Boolean,
    siteName: String,
    accountNumber: String,
    onSiteNameChanged: (String) -> Unit,
    onAccountNumberChanged: (String) -> Unit,
    onAccountTypeChanged: (SiteLinkAccountType) -> Unit,
    onRequestSiteLink: () -> Unit = {},
) {
    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 500.dp,
        sheetContent = {
            var accountType by remember { mutableStateOf(SiteLinkAccountType.TILL) }

            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxHeight(fraction = .5f)
                    .verticalScroll(scrollState)
            ) {
                OutlinedTextField(
                    value = siteName,
                    onValueChange = { onSiteNameChanged(it) },
                    label = { Text("Site Name e.g. Bingwa Enterprises") },
                    keyboardOptions = KeyboardOptions.Default.copy(
                        capitalization = KeyboardCapitalization.Words
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Account Type")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    RadioButton(selected = accountType == SiteLinkAccountType.TILL, onClick = {
                        accountType = SiteLinkAccountType.TILL
                        onAccountTypeChanged(SiteLinkAccountType.TILL)
                    })
                    Text("Till", modifier = Modifier.clickable {
                        accountType = SiteLinkAccountType.TILL
                        onAccountTypeChanged(SiteLinkAccountType.TILL)
                    })
                    Spacer(modifier = Modifier.weight(2f))

                    RadioButton(selected = accountType == SiteLinkAccountType.MPESA, onClick = {
                        accountType = SiteLinkAccountType.MPESA
                        onAccountTypeChanged(SiteLinkAccountType.MPESA)
                    })
                    Text("M-Pesa", modifier = Modifier.clickable {
                        accountType = SiteLinkAccountType.MPESA
                        onAccountTypeChanged(SiteLinkAccountType.MPESA)
                    })
                    Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { onAccountNumberChanged(it) },
                    label = { Text(text = if (accountType == SiteLinkAccountType.TILL) "Till Number" else "M-Pesa Number") },
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(16.dp))

                CustomButton(
                    onClick = onRequestSiteLink,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (!isLoading) "Generate" else "Generating...",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    ) { }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun RequestSiteLinkBottomSheetPreview() {
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    )
    
    RequestSiteLinkBottomSheet(
        scaffoldState = scaffoldState,
        isLoading = false,
        siteName = "",
        accountNumber = "12654",
        onSiteNameChanged = {},
        onAccountNumberChanged = {},
        onAccountTypeChanged = {},
        onRequestSiteLink = {},
    )
}