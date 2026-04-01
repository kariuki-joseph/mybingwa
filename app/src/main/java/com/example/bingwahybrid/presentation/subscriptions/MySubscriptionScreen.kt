package com.example.bingwahybrid.presentation.subscriptions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.features.enums.FeatureCodes
import com.example.bingwahybrid.domain.features.model.Feature
import com.example.bingwahybrid.domain.features.model.FeaturePass
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.subscriptions.components.SubscriptionItemComponent
import com.example.bingwahybrid.presentation.subscriptions.viewmodels.SubscriptionsViewModel
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySubscriptionScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    viewModel: SubscriptionsViewModel = hiltViewModel(),
) {
    val featureCode = navController?.currentBackStackEntry
        ?.arguments?.getString("featureCode")

    LaunchedEffect(featureCode) {
        if (!featureCode.isNullOrEmpty()) {
            viewModel.setFeatureCode(featureCode, fetchPasses = true)
        }
    }

    val currentFeature by viewModel.currentFeatureCode.collectAsState()
    val availablePasses by viewModel.availablePasses.collectAsState()
    val selectedPass by viewModel.selectedFeaturePass.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoadingPasses by viewModel.isLoadingPasses.collectAsState()

    val unlimitedLimit by viewModel.unlimitedLimit.collectAsState()
    val limitedLimit by viewModel.limitedLimit.collectAsState()

    val unlimitedPassLimitFormatted = remember(unlimitedLimit) {
        val totalMinutes = unlimitedLimit / (60 * 1000)
        val hours = totalMinutes / 60
        val days = hours / 24
        val remainingHours = hours % 24
        val minutes = totalMinutes % 60
        String.format(Locale.getDefault(), "%dd %02dh %02dmin", days, remainingHours, minutes)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text(text = "Subscriptions")
            }, navigationIcon = {
                IconButton(onClick = { navController?.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            })
        },
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            if (isLoadingPasses) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(top = 16.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            } else if (errorMessage != null) {
                Text(
                    text = "Error: $errorMessage",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center

                ) {
                    TextButton(
                        onClick = { viewModel.retryFetchPasses() },

                        ) {
                        Text(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            ),
                            text = "Retry"
                        )
                    }
                }

            } else {
                MySubscriptionScreenContent(
                    unlimitedPlanBal = unlimitedPassLimitFormatted,
                    limitedPlanBal = limitedLimit,
                    currentFeature = currentFeature,
                    passes = availablePasses,
                    selectedPass = selectedPass,
                    onSelectPass = { subscription -> viewModel.setChosenPass(subscription) },
                    onContinue = {
                        selectedPass?.let {
                            navController?.navigate(Route.PayWithAirtime.name)
                        }
                    },
                    onRedeemCoupon = {
                        val redeemFeatureCode = currentFeature?.code
                            ?: featureCode
                            ?: FeatureCodes.SUBSCRIPTION_BINGWAHYBRID
                        navController?.navigate(
                            Route.RedeemCoupon.withFeatureCode(redeemFeatureCode)
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun MySubscriptionScreenContent(
    unlimitedPlanBal: String,
    limitedPlanBal: Long,
    currentFeature: Feature? = null,
    passes: List<FeaturePass>,
    selectedPass: FeaturePass?,
    onSelectPass: (FeaturePass) -> Unit,
    onContinue: () -> Unit,
    onRedeemCoupon: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = unlimitedPlanBal,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                ),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Remaining",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.Gray
                )
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "$limitedPlanBal",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                ),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "No-Expiry Tokens",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.Gray
                )
            )

        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = currentFeature?.name ?: "All Passes",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        if (passes.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No passes available at the moment.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(passes) { subscription ->
                    SubscriptionItemComponent(
                        featurePass = subscription,
                        onClick = { onSelectPass(subscription) },
                        isActive = selectedPass?.id == subscription.id
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center

        ) {
            CustomButton(
                onClick = onContinue,
                enabled = selectedPass != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Activate", style = TextStyle(
                            fontSize = 16.sp, fontWeight = FontWeight.Bold
                        ), modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement = Arrangement.Center

        ) {
            TextButton(onClick = { onRedeemCoupon() }) {
                Text(
                    text = "Have a promo code? Redeem here",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,

                        )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MySubscriptionScreenPreview() {
    val unlimitedPlanBal = "2 days"
    val limitedPlanLimit = 2L
    val subscriptionPackages = listOf(
        FeaturePass(
            id = UUID.randomUUID().toString(),
            name = "Daily Plan",
            price = 20,
            description = "Daily plan",
            limit = 24.0,
            type = SubscriptionType.UNLIMITED,
            isActive = false
        ), FeaturePass(
            id = UUID.randomUUID().toString(),
            name = "Weekly Plan",
            price = 100,
            description = "Weekly plan",
            limit = 726.0,
            type = SubscriptionType.UNLIMITED,
            isActive = true
        )
    )

    MySubscriptionScreenContent(
        unlimitedPlanBal = unlimitedPlanBal,
        limitedPlanBal = limitedPlanLimit,
        passes = subscriptionPackages,
        selectedPass = subscriptionPackages[1],
        onSelectPass = {},
        onContinue = {},
        onRedeemCoupon = {}
    )
}
