package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.data.enums.OfferAction
import com.example.bingwahybrid.ui.components.AddOfferBottomSheet
import com.example.bingwahybrid.ui.components.EditOfferBottomSheet
import com.example.bingwahybrid.ui.components.OfferItem
import com.example.bingwahybrid.ui.components.OfferScreenFilterChips
import com.example.bingwahybrid.ui.viewmodel.OffersViewModel

@Composable
fun OffersScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val viewModel: OffersViewModel = hiltViewModel()
    val offers = viewModel.filteredOffers.collectAsState().value
    val selectedAction = viewModel.selectedAction.collectAsState().value

    DrawerScaffoldScreen(
        navController = navController,
        topBarTitle = "My Offers"
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(vertical = 1.dp, horizontal = 8.dp)
        ) {
            // Add Offer Icon
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = { viewModel.setAction(OfferAction.ACTION_ADD_NEW) } ) {
                    Icon(
                        Icons.Filled.AddBox,
                        contentDescription = "Add",
                        modifier = Modifier.padding(4.dp)
                            .size(96.dp)
                    )
                }
            }

            OfferScreenFilterChips()
            LazyColumn(
                modifier = modifier.padding(8.dp)
            ) {
                items(offers) { offer ->
                    OfferItem(
                        offer = offer,
                        onEditClick = { viewModel.onEditClick(offer) }
                    )
                }
            }
        }
    }

    if (selectedAction == OfferAction.ACTION_ADD_NEW) {
        AddOfferBottomSheet()
    }

    if(selectedAction == OfferAction.ACTION_EDIT) {
        EditOfferBottomSheet()
    }
}