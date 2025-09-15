package com.example.bingwahybrid.presentation.offers.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.presentation.offers.viewmodel.OffersViewModel
import java.util.UUID

@Composable
fun OfferSettingsScreen(
    modifier: Modifier = Modifier,
    offerId: UUID,
    navHostController: NavHostController,
    viewModel: OffersViewModel = hiltViewModel()
) {

}