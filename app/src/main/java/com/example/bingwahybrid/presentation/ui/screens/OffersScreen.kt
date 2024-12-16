package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.ui.components.OfferItem
import com.example.bingwahybrid.presentation.ui.components.OfferScreenFilterChips
import com.example.bingwahybrid.presentation.viewmodel.OffersViewModel
import com.example.bingwahybrid.presentation.viewmodel.SharedOffersRepository

@Composable
fun OffersScreen(
    navController: NavHostController,
    viewModel: OffersViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
        .padding(vertical = 8.dp, horizontal = 16.dp),
) {
    val offers by viewModel.filteredOffers.collectAsState()
    val selectedOfferType by viewModel.selectedOfferType.collectAsState()

    var isFabExpanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(if (isFabExpanded) 45f else 0f, label = "")

    DrawerScaffoldScreen(
        navController = navController,
        topBarTitle = "My Offers"
    ) {
        Scaffold(
            floatingActionButton = {
                // Add a Box to hold the overlay and the FAB
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    if (isFabExpanded) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.4f))
                                .clickable(
                                    onClick = {},
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                )
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.BottomEnd)
                    ) {
                        // AnimatedVisibility for Bundles
                        AnimatedVisibility(visible = isFabExpanded) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    viewModel.setOfferTypeToAdd(OfferType.DATA)
                                    navController.navigate(Route.AddOffer.name)
                                }
                            ) {
                                Text(
                                    text = "Bundles",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.animateEnterExit(
                                        enter = slideInHorizontally() + fadeIn(),
                                        exit = slideOutHorizontally() + fadeOut()
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                FloatingActionButton(
                                    onClick = {
                                        viewModel.setOfferTypeToAdd(OfferType.DATA)
                                        navController.navigate(Route.AddOffer.name)
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .animateEnterExit(
                                            enter = scaleIn() + fadeIn(),
                                            exit = scaleOut() + fadeOut()
                                        )
                                ) {
                                    Icon(Icons.Default.Language, contentDescription = "Bundles")
                                }
                            }
                        }

                        // AnimatedVisibility for Airtime
                        AnimatedVisibility(visible = isFabExpanded) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    viewModel.setOfferTypeToAdd(OfferType.VOICE)
                                    navController.navigate(Route.AddOffer.name)
                                }
                            ) {
                                Text(
                                    text = "Airtime",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.animateEnterExit(
                                        enter = slideInHorizontally() + fadeIn(),
                                        exit = slideOutHorizontally() + fadeOut()
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                FloatingActionButton(
                                    onClick = {
                                        viewModel.setOfferTypeToAdd(OfferType.VOICE)
                                        navController.navigate(Route.AddOffer.name)
                                    },
                                    modifier = Modifier
                                        .animateEnterExit(
                                            enter = scaleIn() + fadeIn(),
                                            exit = scaleOut() + fadeOut()
                                        )
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = "Airtime")
                                }
                            }
                        }

                        // AnimatedVisibility for SMS
                        AnimatedVisibility(visible = isFabExpanded) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    viewModel.setOfferTypeToAdd(OfferType.SMS)
                                    navController.navigate(Route.AddOffer.name)
                                }
                            ) {
                                Text(
                                    text = "SMS",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.animateEnterExit(
                                        enter = slideInHorizontally() + fadeIn(),
                                        exit = slideOutHorizontally() + fadeOut()
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                FloatingActionButton(
                                    onClick = {
                                        viewModel.setOfferTypeToAdd(OfferType.SMS)
                                        navController.navigate(Route.AddOffer.name)
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .animateEnterExit(
                                            enter = scaleIn() + fadeIn(),
                                            exit = scaleOut() + fadeOut()
                                        )
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Message,
                                        contentDescription = "SMS"
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        // Main FAB
                        FloatingActionButton(
                            onClick = { isFabExpanded = !isFabExpanded },
                            modifier = Modifier
                                .rotate(rotationAngle)
                                .align(Alignment.End)
                        ) {
                            Icon(
                                imageVector = if (isFabExpanded) Icons.Default.Close else Icons.Default.Add,
                                contentDescription = if (isFabExpanded) "Close" else "Add"
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
            ) {
                OfferScreenFilterChips(
                    onOfferTypeSelected = { offerType -> viewModel.onOfferTypeSelected(offerType) },
                    selectedOfferType = selectedOfferType
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(offers) { offer ->
                        OfferItem(
                            offer = offer,
                            onEditClick = {
                                navController.navigate("offers/edit/${offer.id}")
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}