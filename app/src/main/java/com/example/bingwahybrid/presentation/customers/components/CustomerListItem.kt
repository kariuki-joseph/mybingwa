package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.utils.formatCurrency
import com.example.bingwahybrid.domain.utils.formatTimeAgo
import java.util.UUID

@Composable
fun CustomerListItem(
    customer: Customer,
    onCustomerClick: (Customer) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCustomerClick(customer) }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = customer.name,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Start
        )
        Text(
            text = customer.phone,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
        Text(
            text = formatCurrency(customer.accountBalance),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
        Text(
            text = formatTimeAgo(customer.lastPurchaseTime, System.currentTimeMillis()),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CustomerListItemPreview() {
    CustomerListItem(
        customer = Customer(
            id = 1,
            stableId = UUID.randomUUID(),
            name = "John Doe",
            phone = "0758826552",
            accountBalance = 2500,
            lastPurchaseTime = System.currentTimeMillis() - 86400000
        ),
        onCustomerClick = {},
    )
}
