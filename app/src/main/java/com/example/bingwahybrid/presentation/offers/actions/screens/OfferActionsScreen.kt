package com.example.bingwahybrid.presentation.offers.actions.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.model.supportsStrictMode
import com.example.bingwahybrid.domain.offers.workflows.model.OfferTransitionRule
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.domain.utils.getIconForOfferType
import com.example.bingwahybrid.presentation.offers.actions.components.OfferActionsFilterChips
import com.example.bingwahybrid.presentation.offers.actions.dto.OfferActionsFilterChip
import com.example.bingwahybrid.presentation.offers.actions.enums.OfferActionsUiState
import com.example.bingwahybrid.presentation.offers.actions.viewmodel.OfferActionsViewModel
import com.example.bingwahybrid.presentation.ui.components.Dot
import com.example.bingwahybrid.presentation.ui.components.SearchBox
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferActionsScreen(
    modifier: Modifier = Modifier,
    offerId: UUID,
    navController: NavHostController,
    viewModel: OfferActionsViewModel = hiltViewModel(),
) {
    val transitionRules by viewModel.transitionRules.collectAsState()
    val allOffers by viewModel.allOffers.collectAsState()
    val currentOffer by viewModel.currentOffer.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    var requestSearchFocus by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSearching) {
        if (!uiState.isSearching) {
            requestSearchFocus = false
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            SnackbarManager.showMessage(scope, it)
            viewModel.resetSnackbarMessage()
        }
    }

    LaunchedEffect(offerId) {
        viewModel.loadTransitionsForOffer(offerId)
    }

    OfferActionsScreenContent(
        modifier = modifier,
        sourceOfferId = offerId,
        uiState = uiState,
        transitionRules = transitionRules,
        allOffers = allOffers,
        currentOffer = currentOffer,
        onNavigateBack = { navController.popBackStack() },
        onFabClick = {
            if (uiState.isSearching) {
                viewModel.stopOfferSearch()
            } else {
                viewModel.startOfferSearch()
            }
        },
        onSearchQueryChange = viewModel::setOfferSearchQuery,
        onExitSearch = viewModel::stopOfferSearch,
        onClearSearchQuery = { viewModel.setOfferSearchQuery("") },
        onFilterSelected = viewModel::setTransactionStatusFilter,
        onPickOffer = viewModel::addTransitionRuleForNextOffer,
        onDeleteRule = viewModel::deleteTransitionRule,
        requestSearchFocus = requestSearchFocus,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OfferActionsScreenContent(
    modifier: Modifier = Modifier,
    sourceOfferId: UUID,
    uiState: OfferActionsUiState,
    transitionRules: List<OfferTransitionRule>,
    allOffers: List<Offer>,
    currentOffer: Offer? = null,
    onNavigateBack: () -> Unit,
    onFabClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onExitSearch: () -> Unit,
    onClearSearchQuery: () -> Unit,
    onFilterSelected: (TransactionStatus) -> Unit,
    onPickOffer: (UUID) -> Unit,
    onDeleteRule: (UUID) -> Unit,
    requestSearchFocus: Boolean,
) {
    var rulePendingDelete by remember { mutableStateOf<OfferTransitionRule?>(null) }

    val filteredRules = transitionRules.filter {
        it.transactionStatus == uiState.selectedTransactionStatusFilter
    }

    val offerActionsFilterChips = buildList {
        if (currentOffer?.supportsStrictMode() == true) {
            add(
                OfferActionsFilterChip.AlreadyRecommended(
                    transitionRules.count {
                        it.transactionStatus == TransactionStatus.FAILED_ALREADY_RECOMMENDED
                    }
                )
            )
        }

        add(
            OfferActionsFilterChip.Failed(
                transitionRules.count {
                    it.transactionStatus == TransactionStatus.FAILED
                }
            )
        )

        add(
            OfferActionsFilterChip.Successful(
                transitionRules.count {
                    it.transactionStatus == TransactionStatus.SUCCESS
                }
            )
        )
    }

    val offerById = rememberOfferByIdLookup(allOffers)

    val pickableOffersForTab = remember(
        allOffers,
        sourceOfferId,
        transitionRules,
        uiState.selectedTransactionStatusFilter,
    ) {
        val alreadyLinkedForTab = transitionRules
            .asSequence()
            .filter { it.transactionStatus == uiState.selectedTransactionStatusFilter }
            .map { it.nextOfferId }
            .toSet()

        allOffers
            .asSequence()
            .filter { it.id != sourceOfferId }
            .filter { it.id !in alreadyLinkedForTab }
            .sortedBy { it.name.lowercase() }
            .toList()
    }

    val hasOtherOffersThanSource = remember(allOffers, sourceOfferId) {
        allOffers.any { it.id != sourceOfferId }
    }

    val offersMatchingSearch = remember(pickableOffersForTab, uiState.searchQuery) {
        val filtered = pickableOffersForTab.filter {
            uiState.searchQuery.isBlank() ||
                    it.name.contains(uiState.searchQuery, ignoreCase = true)
        }

        val typePriority = mapOf(
            OfferType.DATA to 0,
            OfferType.VOICE to 1,
            OfferType.SMS to 2,
        )

        filtered.sortedBy { offer ->
            typePriority[offer.type] ?: Int.MAX_VALUE
        }
    }

    rulePendingDelete?.let { rule ->
        val nextName = offerById[rule.nextOfferId]?.name ?: "Unknown offer"
        AlertDialog(
            onDismissRequest = { rulePendingDelete = null },
            title = { Text("Remove action?") },
            text = {
                Text(
                    "Remove the transition to \"$nextName\" for this transaction outcome?",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteRule(rule.id)
                        rulePendingDelete = null
                    },
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { rulePendingDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    Scaffold(
        topBar = {
            if (uiState.isSearching) {
                TopAppBar(
                    title = {
                        SearchBox(
                            searchText = uiState.searchQuery,
                            onSearchTextChange = onSearchQueryChange,
                            onBackPress = onExitSearch,
                            onCloseSearch = onClearSearchQuery,
                            placeholder = "Search offer...",
                            requestFocus = requestSearchFocus,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    navigationIcon = {},
                )
            } else {
                TopAppBar(
                    title = { Text("Offer Actions") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onFabClick) {
                Icon(
                    imageVector = if (uiState.isSearching) Icons.Default.Close else Icons.Default.Add,
                    contentDescription = if (uiState.isSearching) "Close Search" else "Add New Action",
                )
            }
        },
    ) { paddingValues ->
        if (uiState.isSearching) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .imePadding(),
            ) {
                when {
                    pickableOffersForTab.isEmpty() -> {
                        OfferSearchPickerEmptyState(
                            variant = if (hasOtherOffersThanSource) {
                                OfferSearchEmptyVariant.AllAlreadyAddedForTab
                            } else {
                                OfferSearchEmptyVariant.NoOtherOffersInCatalog
                            },
                            searchQuery = uiState.searchQuery,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 48.dp),
                        )
                    }

                    offersMatchingSearch.isEmpty() -> {
                        OfferSearchPickerEmptyState(
                            variant = OfferSearchEmptyVariant.NoSearchMatches,
                            searchQuery = uiState.searchQuery,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 48.dp),
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 8.dp),
                        ) {
                            itemsIndexed(
                                items = offersMatchingSearch,
                                key = { _, offer -> offer.id },
                            ) { index, offer ->
                                OfferPickerRow(
                                    offer = offer,
                                    onClick = { onPickOffer(offer.id) },
                                )
                                if (index < offersMatchingSearch.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
            ) {
                OfferActionsFilterChips(
                    filterChips = offerActionsFilterChips,
                    selectedTransactionStatus = uiState.selectedTransactionStatusFilter,
                    onFilterSelected = onFilterSelected,
                )

                if (filteredRules.isEmpty()) {
                    OfferTransactionFlowsEmptyState(
                        selectedTransactionStatus = uiState.selectedTransactionStatusFilter,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 32.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        itemsIndexed(
                            items = filteredRules,
                            key = { _, rule -> rule.id },
                        ) { index, rule ->
                            OfferTransitionRuleRow(
                                rule = rule,
                                nextOffer = offerById[rule.nextOfferId],
                                onRequestRemove = { rulePendingDelete = rule },
                            )
                            if (index < filteredRules.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferPickerRow(
    offer: Offer,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = getIconForOfferType(offer.type),
            contentDescription = "Offer Icon",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = modifier
                .weight(1f)
                .clickable(onClick = onClick)
                .padding(vertical = 14.dp),
        ) {
            Text(
                text = offer.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            OfferPriceUssdSubtextRow(
                price = offer.price,
                ussdCode = offer.ussdCode,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }

}

@Composable
private fun OfferPriceUssdSubtextRow(
    price: Int,
    ussdCode: String,
    modifier: Modifier = Modifier,
) {
    val subtextColor = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Ksh.$price",
            style = MaterialTheme.typography.labelSmall,
            color = subtextColor,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Dot(color = subtextColor, modifier = Modifier.size(4.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = ussdCode,
            style = MaterialTheme.typography.labelSmall,
            color = subtextColor,
        )
    }
}

@Composable
private fun rememberOfferByIdLookup(
    offers: List<Offer>,
): Map<UUID, Offer> {
    return remember(offers) {
        offers.associateBy { it.id }
    }
}

@Composable
private fun OfferTransactionFlowsEmptyState(
    selectedTransactionStatus: TransactionStatus,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Inbox,
                contentDescription = null,
                modifier = Modifier.padding(bottom = 8.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = when (selectedTransactionStatus) {
                    TransactionStatus.FAILED_ALREADY_RECOMMENDED ->
                        "No actions on already recommended"

                    TransactionStatus.SUCCESS ->
                        "No actions on success"

                    TransactionStatus.FAILED ->
                        "No actions on fail"

                    else -> "No matching actions"
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private enum class OfferSearchEmptyVariant {
    NoOtherOffersInCatalog,
    AllAlreadyAddedForTab,
    NoSearchMatches,
}

@Composable
private fun OfferSearchPickerEmptyState(
    variant: OfferSearchEmptyVariant,
    searchQuery: String,
    modifier: Modifier = Modifier,
) {
    val (icon, message) = when (variant) {
        OfferSearchEmptyVariant.NoOtherOffersInCatalog ->
            Icons.Default.Inbox to "You have no other offers to add"

        OfferSearchEmptyVariant.AllAlreadyAddedForTab ->
            Icons.Default.Inbox to "Every other offer is already an action for this outcome."

        OfferSearchEmptyVariant.NoSearchMatches ->
            Icons.Default.Search to "No offers matching \"$searchQuery\". Try a different search."
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(horizontal = 24.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.padding(bottom = 8.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun OfferTransitionRuleRow(
    rule: OfferTransitionRule,
    nextOffer: Offer?,
    onRequestRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        Icon(
            imageVector = nextOffer?.let { getIconForOfferType(it.type) }
                ?: Icons.AutoMirrored.Filled.Help,
            contentDescription = "Offer Type",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nextOffer?.name ?: "Unknown offer",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            nextOffer?.let { offer ->
                OfferPriceUssdSubtextRow(
                    price = offer.price,
                    ussdCode = offer.ussdCode,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            if (rule.priority != 0) {
                Text(
                    text = "Priority ${rule.priority}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }

        IconButton(onClick = onRequestRemove) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove action",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val previewSourceOfferId: UUID = UUID.fromString("10000000-0000-0000-0000-000000000001")
private val previewTargetOfferId: UUID = UUID.fromString("20000000-0000-0000-0000-000000000002")
private val previewOtherOfferId: UUID = UUID.fromString("30000000-0000-0000-0000-000000000003")

private fun previewOffers(): List<Offer> = listOf(
    Offer(
        id = previewSourceOfferId,
        name = "Source bundle",
        ussdCode = "*123#",
        price = 50,
        type = OfferType.DATA,
    ),
    Offer(
        id = previewTargetOfferId,
        name = "Fallback daily",
        ussdCode = "*456#",
        price = 20,
        type = OfferType.DATA,
    ),
    Offer(
        id = previewOtherOfferId,
        name = "SMS pack",
        ussdCode = "*789#",
        price = 10,
        type = OfferType.SMS,
    ),
)

private fun previewTransitionRules(): List<OfferTransitionRule> = listOf(
    OfferTransitionRule(
        id = UUID.fromString("a0000000-0000-0000-0000-000000000001"),
        sourceOfferId = previewSourceOfferId,
        transactionStatus = TransactionStatus.SUCCESS,
        nextOfferId = previewTargetOfferId,
        priority = 0,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OfferActionsScreenPreviewSample() {
    MaterialTheme {
        OfferActionsScreenContent(
            sourceOfferId = previewSourceOfferId,
            uiState = OfferActionsUiState(
                isSearching = false,
                selectedTransactionStatusFilter = TransactionStatus.SUCCESS,
            ),
            transitionRules = previewTransitionRules(),
            allOffers = previewOffers(),
            onNavigateBack = {},
            onFabClick = {},
            onSearchQueryChange = {},
            onExitSearch = {},
            onClearSearchQuery = {},
            onFilterSelected = {},
            onPickOffer = {},
            onDeleteRule = {},
            requestSearchFocus = false,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(
    showBackground = true,
    name = "Offer Actions Screen",
    heightDp = 720,
    widthDp = 400,
)
@Composable
private fun OfferActionsScreenPreview() {
    OfferActionsScreenPreviewSample()
}

@Preview(showBackground = true, heightDp = 720, widthDp = 400)
@Composable
private fun OfferActionsScreenContentPreview_Search() {
    MaterialTheme {
        OfferActionsScreenContent(
            sourceOfferId = previewSourceOfferId,
            uiState = OfferActionsUiState(
                isSearching = true,
                searchQuery = "daily",
                selectedTransactionStatusFilter = TransactionStatus.SUCCESS,
            ),
            transitionRules = previewTransitionRules(),
            allOffers = previewOffers(),
            onNavigateBack = {},
            onFabClick = {},
            onSearchQueryChange = {},
            onExitSearch = {},
            onClearSearchQuery = {},
            onFilterSelected = {},
            onPickOffer = {},
            onDeleteRule = {},
            requestSearchFocus = true,
        )
    }
}

@Preview(showBackground = true, heightDp = 720, widthDp = 400)
@Composable
private fun OfferActionsScreenContentPreview_EmptyFilter() {
    MaterialTheme {
        OfferActionsScreenContent(
            sourceOfferId = previewSourceOfferId,
            uiState = OfferActionsUiState(
                isSearching = false,
                selectedTransactionStatusFilter = TransactionStatus.FAILED,
            ),
            transitionRules = previewTransitionRules(),
            allOffers = previewOffers(),
            onNavigateBack = {},
            onFabClick = {},
            onSearchQueryChange = {},
            onExitSearch = {},
            onClearSearchQuery = {},
            onFilterSelected = {},
            onPickOffer = {},
            onDeleteRule = {},
            requestSearchFocus = false,
        )
    }
}
