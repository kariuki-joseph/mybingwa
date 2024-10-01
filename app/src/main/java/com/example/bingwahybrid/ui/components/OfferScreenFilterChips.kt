package com.example.bingwahybrid.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PhoneInTalk
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun OfferScreenFilterChips(
    onAllClick: () -> Unit,
    onDataClick: () -> Unit,
    onAirtimeClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .padding(top = 16.dp),
    ){
        AssistChip(
            label = { Text("All") },
            onClick = onAllClick,
            modifier = Modifier.padding(end = 8.dp)
        )
        AssistChip(
            label = { Text("Data") },
            onClick = onDataClick,
            leadingIcon = {
                Icon(Icons.Outlined.Language, contentDescription = "Data")
            },
            modifier = Modifier.padding(end = 8.dp)
        )
        AssistChip(
            label = { Text("Airtime") },
            onClick = onAirtimeClick,
            leadingIcon = {
                Icon(Icons.Outlined.PhoneInTalk, contentDescription = "Airtime")
            },
            modifier = Modifier.padding(end = 8.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OfferScreenFilterChipsPreview() {
    OfferScreenFilterChips(
        onAllClick = { /* Preview action */ },
        onDataClick = { /* Preview action */ },
        onAirtimeClick = { /* Preview action */ }
    )
}
