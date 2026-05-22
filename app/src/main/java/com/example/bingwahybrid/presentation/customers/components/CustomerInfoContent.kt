package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import java.util.UUID

@Composable
fun CustomerInfoContent(
    customer: Customer,
    isActionLoading: Boolean,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CustomerInfoField(label = "Name", value = customer.name)
                CustomerInfoPhoneField(phone = customer.phone)
                if (customer.isBlackListed) {
                    Text(
                        text = "Blacklisted",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        CustomButton(
            primary = true,
            enabled = !isActionLoading,
            onClick = onEdit,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Edit",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Preview(showBackground = true, name = "Customer Info Content")
@Composable
private fun CustomerInfoContentPreview() {
    CustomerInfoContent(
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

@Preview(showBackground = true, name = "Customer Info Content — Blacklisted")
@Composable
private fun CustomerInfoContentBlacklistedPreview() {
    CustomerInfoContent(
        customer = Customer(
            id = 1,
            stableId = UUID.randomUUID(),
            name = "John Doe",
            phone = "0712345678",
            isBlackListed = true,
        ),
        isActionLoading = false,
        onEdit = {},
    )
}
