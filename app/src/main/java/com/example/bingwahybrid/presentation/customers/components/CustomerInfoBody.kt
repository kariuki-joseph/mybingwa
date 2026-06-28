package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.presentation.customers.viewmodel.CustomerInfoViewModel
import java.util.UUID

@Composable
fun CustomerInfoBody(
    modifier: Modifier = Modifier,
    loadingState: LoadingState,
    customer: Customer?,
    isActionLoading: Boolean,
    onEdit: (Customer) -> Unit,
    onGoBack: () -> Unit = {},
) {
    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        when (loadingState) {
            is LoadingState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 48.dp),
                )
            }

            is LoadingState.Failure -> {
                CustomerInfoUnavailableContent(
                    message = loadingState.error,
                    onGoBack = onGoBack,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }

            is LoadingState.Success, LoadingState.Idle -> {
                customer?.let {
                    CustomerInfoContent(
                        customer = it,
                        isActionLoading = isActionLoading,
                        onEdit = { onEdit(it) },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                } ?: CustomerInfoUnavailableContent(
                    message = CustomerInfoViewModel.CONTACT_NOT_FOUND_MESSAGE,
                    onGoBack = onGoBack,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }
}

@Composable
private fun CustomerInfoUnavailableContent(
    message: String,
    onGoBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 48.dp)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = Icons.Default.PersonOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        OutlinedButton(onClick = onGoBack) {
            Text("Go back")
        }
    }
}

@Preview(showBackground = true, name = "Customer Info Body")
@Composable
private fun CustomerInfoBodyPreview() {
    CustomerInfoBody(
        loadingState = LoadingState.Success(""),
        customer = Customer(
            id = 1,
            stableId = UUID.randomUUID(),
            name = "John Doe",
            phone = "0712345678",
        ),
        isActionLoading = false,
        onEdit = {},
    )
}

@Preview(showBackground = true, name = "Customer Info Body — Loading")
@Composable
private fun CustomerInfoBodyLoadingPreview() {
    CustomerInfoBody(
        loadingState = LoadingState.Loading,
        customer = null,
        isActionLoading = false,
        onEdit = {},
    )
}

@Preview(showBackground = true, name = "Customer Info Body — Not found")
@Composable
private fun CustomerInfoBodyErrorPreview() {
    CustomerInfoBody(
        loadingState = LoadingState.Failure(CustomerInfoViewModel.CONTACT_NOT_FOUND_MESSAGE),
        customer = null,
        isActionLoading = false,
        onEdit = {},
        onGoBack = {},
    )
}
