package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.bingwahybrid.domain.customers.model.Customer
import java.util.UUID

internal fun formatCustomerFirstNameForAction(customerName: String): String {
    val firstName = customerName.trim().substringBefore(' ').ifBlank { customerName.trim() }
    return if (firstName.length > 5) "${firstName.take(5)}..." else firstName
}

@Composable
fun CustomerInfoTopBarActions(
    customer: Customer,
    isActionLoading: Boolean,
    onToggleBlock: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    IconButton(
        onClick = { menuExpanded = true },
        enabled = !isActionLoading,
    ) {
        Icon(Icons.Default.MoreVert, contentDescription = "More actions")
    }

    DropdownMenu(
        expanded = menuExpanded,
        onDismissRequest = { menuExpanded = false },
    ) {
        DropdownMenuItem(
            text = {
                val firstName = formatCustomerFirstNameForAction(customer.name)
                if (customer.isBlackListed) {
                    Text(text = "Unblock $firstName")
                } else {
                    Text(
                        text = "Block $firstName",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            leadingIcon = {
                if (customer.isBlackListed) {
                    Icon(
                        imageVector = Icons.Outlined.LockOpen,
                        contentDescription = null,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Block,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            },
            onClick = {
                menuExpanded = false
                onToggleBlock()
            },
            enabled = !isActionLoading,
        )
        DropdownMenuItem(
            text = {
                Text(
                    text = "Delete Contact",
                    color = MaterialTheme.colorScheme.error,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            onClick = {
                menuExpanded = false
                onDeleteClick()
            },
            enabled = !isActionLoading,
        )
    }
}

@Preview(showBackground = true, name = "Block action")
@Composable
private fun CustomerInfoTopBarActionsPreview() {
    MaterialTheme {
        CustomerInfoTopBarActions(
            customer = Customer(
                id = 1,
                stableId = UUID.randomUUID(),
                name = "John Doe",
                phone = "0712345678",
            ),
            isActionLoading = false,
            onToggleBlock = {},
            onDeleteClick = {},
        )
    }
}

@Preview(showBackground = true, name = "Block action — long name")
@Composable
private fun CustomerInfoTopBarActionsLongNamePreview() {
    MaterialTheme {
        CustomerInfoTopBarActions(
            customer = Customer(
                id = 1,
                stableId = UUID.randomUUID(),
                name = "Josephine Mwangi",
                phone = "0712345678",
            ),
            isActionLoading = false,
            onToggleBlock = {},
            onDeleteClick = {},
        )
    }
}
