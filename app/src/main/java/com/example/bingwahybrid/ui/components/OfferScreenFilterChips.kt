package com.example.bingwahybrid.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PhoneInTalk
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.ui.viewmodel.OffersViewModel

@Composable
fun OfferScreenFilterChips(
    viewModel: OffersViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
        .padding(vertical = 8.dp, horizontal = 16.dp)
) {
    val selectedOffer = viewModel.selectedOfferType.collectAsState().value
    Row {
        AssistChip(
            label = { Text("All") },
            onClick = { viewModel.onSelectOffer(null) },
            leadingIcon = {
                if(selectedOffer == null){
                    Icon(Icons.Outlined.Check, contentDescription = "Selected")
                }
            },
            modifier = Modifier.padding(end = 8.dp)
        )
        AssistChip(
            label = { Text("Data") },
            onClick = { viewModel.onSelectOffer(OfferType.DATA) },
            leadingIcon = {
                Icon(Icons.Outlined.Language, contentDescription = "Data")
            },
            modifier = Modifier.padding(end = 8.dp)
        )
        AssistChip(
            label = { Text("Airtime") },
            onClick = { viewModel.onSelectOffer(OfferType.VOICE) },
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
    OfferScreenFilterChips()
}