package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.bingwahybrid.domain.customers.model.Customer
import java.util.UUID

@Composable
fun ContactsSearchContent(
    customers: List<Customer>,
    searchQuery: String,
    isLoading: Boolean,
    isSearchDebouncing: Boolean,
    selectionMode: Boolean,
    selectedCustomerPhones: Set<String>,
    onNewContactClick: () -> Unit,
    onCustomerClick: (Customer) -> Unit,
    onCustomerLongPress: (Customer) -> Unit,
    modifier: Modifier = Modifier,
) {
    val showLoading = isLoading || isSearchDebouncing
    val isSearching = searchQuery.trim().isNotEmpty() || isSearchDebouncing

    when {
        showLoading -> {
            ContactsSearchLoadingState(
                isSearching = isSearching,
                modifier = modifier,
            )
        }

        customers.isEmpty() -> {
            ContactsSearchEmptyState(
                searchQuery = searchQuery,
                modifier = modifier,
            )
        }

        else -> {
            ContactsSearchList(
                customers = customers,
                selectionMode = selectionMode,
                selectedCustomerPhones = selectedCustomerPhones,
                onNewContactClick = onNewContactClick,
                onCustomerClick = onCustomerClick,
                onCustomerLongPress = onCustomerLongPress,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun ContactsSearchList(
    customers: List<Customer>,
    selectionMode: Boolean,
    selectedCustomerPhones: Set<String>,
    onNewContactClick: () -> Unit,
    onCustomerClick: (Customer) -> Unit,
    onCustomerLongPress: (Customer) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        if (!selectionMode) {
            item(key = "new_contact") {
                ListItem(
                    modifier = Modifier.clickable(onClick = onNewContactClick),
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    headlineContent = {
                        Text(
                            text = "New contact",
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                )
                HorizontalDivider()
            }
        }

        items(customers, key = { it.phone }) { customer ->
            ContactDirectoryListItem(
                customer = customer,
                selected = selectedCustomerPhones.contains(customer.phone),
                selectionMode = selectionMode,
                onClick = { onCustomerClick(customer) },
                onLongPress = { onCustomerLongPress(customer) },
            )
            HorizontalDivider()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactsSearchContentPreview() {
    ContactsSearchContent(
        customers = listOf(
            Customer(
                id = 1,
                stableId = UUID.randomUUID(),
                name = "John Doe",
                phone = "0711111111",
            ),
        ),
        searchQuery = "",
        isLoading = false,
        isSearchDebouncing = false,
        selectionMode = false,
        selectedCustomerPhones = emptySet(),
        onNewContactClick = {},
        onCustomerClick = {},
        onCustomerLongPress = {},
    )
}
