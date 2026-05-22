package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.customers.model.Customer
import java.util.UUID

@Composable
fun CustomersListContent(
    modifier: Modifier = Modifier,
    customers: List<Customer>,
    onCustomerClick: (Customer) -> Unit,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .background(MaterialTheme.colorScheme.surface),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Name",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Phone",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Bal (Ksh)",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Last Purchase",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
        }

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(customers) { customer ->
                CustomerListItem(customer = customer, onCustomerClick = onCustomerClick)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CustomersListContentPreview() {
    CustomersListContent(
        customers = listOf(
            Customer(
                id = 1,
                stableId = UUID.randomUUID(),
                name = "John Doe",
                phone = "0758826552",
                accountBalance = 2500,
                lastPurchaseTime = System.currentTimeMillis() - 86400000
            ),
            Customer(
                id = 2,
                stableId = UUID.randomUUID(),
                name = "Kim Jong",
                phone = "0758826553",
                accountBalance = 20,
                lastPurchaseTime = System.currentTimeMillis() - 86400000
            )
        ),
        onCustomerClick = {},
    )
}
