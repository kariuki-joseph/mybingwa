package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.bingwahybrid.domain.customers.model.Customer
import java.util.UUID

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContactDirectoryListItem(
    customer: Customer,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongPress,
            ),
    ) {
        ListItem(
            colors = ListItemDefaults.colors(
                containerColor = backgroundColor,
            ),
            leadingContent = {
                Box {
                    ContactAvatar(name = customer.name, phone = customer.phone)
                    if (selectionMode && selected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.BottomEnd),
                        )
                    }
                }
            },
            headlineContent = {
                Text(text = customer.name)
            },
            supportingContent = {
                Text(
                    text = customer.phone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactDirectoryListItemPreview() {
    ContactDirectoryListItem(
        customer = Customer(
            id = 1,
            stableId = UUID.randomUUID(),
            name = "Jane Doe",
            phone = "0712345678",
        ),
        selected = false,
        selectionMode = false,
        onClick = {},
        onLongPress = {},
    )
}
