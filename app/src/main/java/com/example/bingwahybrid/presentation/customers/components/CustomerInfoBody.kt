package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.enums.LoadingState
import java.util.UUID

@Composable
fun CustomerInfoBody(
    modifier: Modifier = Modifier,
    loadingState: LoadingState,
    customer: Customer?,
    isActionLoading: Boolean,
    onEdit: (Customer) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (loadingState) {
            is LoadingState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.padding(32.dp))
            }

            is LoadingState.Failure -> {
                Text(
                    text = loadingState.error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }

            is LoadingState.Success, LoadingState.Idle -> {
                customer?.let {
                    CustomerInfoContent(
                        customer = it,
                        isActionLoading = isActionLoading,
                        onEdit = { onEdit(it) },
                    )
                }
            }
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

@Preview(showBackground = true, name = "Customer Info Body — Error")
@Composable
private fun CustomerInfoBodyErrorPreview() {
    CustomerInfoBody(
        loadingState = LoadingState.Failure("Customer not found"),
        customer = null,
        isActionLoading = false,
        onEdit = {},
    )
}
