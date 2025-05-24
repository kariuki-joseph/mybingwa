package com.example.bingwahybrid.presentation.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.model.AutoReply
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.viewmodel.AutoReplyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoReplyScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: AutoReplyViewModel = hiltViewModel(),
) {
    val autoReplies by viewModel.autoRepliesFlow.collectAsState()

    LaunchedEffect(autoReplies) {
        Log.d("AutoReps", "AutoReplies changed to $autoReplies")
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AutoReply Messages") },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Route.EditAutoReplyMessage.name)
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Auto Reply Message"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            AutoReplyScreenContent(
                autoReplies = autoReplies,
                onActiveStatusChanged = { autoReply, status ->
                    viewModel.onAutoReplyStatusChanged(autoReply, status)
                },
                onEdit = { autoReply ->
                    navController.navigate(
                        Route.EditAutoReplyMessage.name.replace(
                            "{id}",
                            autoReply.id.toString()
                        )
                    )
                }
            )
        }
    }
}

@Composable
fun AutoReplyScreenContent(
    autoReplies: List<AutoReply>,
    onActiveStatusChanged: (AutoReply, Boolean) -> Unit,
    onEdit: (AutoReply) -> Unit,
) {
    LazyColumn {
        items(
            items = autoReplies,
            key = { autoReply -> autoReply.id }
        ) { autoReply ->
            AutoReplyItem(
                autoReply = autoReply,
                onActiveStatusChanged = onActiveStatusChanged,
                onEdit = onEdit
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Spacer(modifier = Modifier.height(70.dp))
        }
    }
}

@Composable
fun AutoReplyItem(
    autoReply: AutoReply,
    onActiveStatusChanged: (AutoReply, Boolean) -> Unit,
    onEdit: (AutoReply) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = autoReply.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = autoReply.message,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontStyle = FontStyle.Italic
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(
                verticalArrangement = Arrangement.SpaceAround,
                horizontalAlignment = Alignment.End
            ) {
                IconButton(
                    onClick = { onEdit(autoReply) },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit",
                        modifier = Modifier
                            .size(38.dp)
                            .padding(8.dp),
                        tint = MaterialTheme.colorScheme.primaryContainer
                    )
                }

                Switch(
                    checked = autoReply.isActive,
                    onCheckedChange = { onActiveStatusChanged(autoReply, it) },
                    modifier = Modifier
                        .scale(.8f),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AutoReplyScreenPreview() {
    val autoReplies = listOf(
        AutoReply(
            id = 1,
            title = "Success AutoReply",
            message = "Offer successful. Thanks for your purchase",
            type = AutoReplyType.SUCCESS,
            isActive = true
        ),
        AutoReply(
            id = 2,
            title = "Failed AutoReply",
            message = "Transaction failed, please try again",
            type = AutoReplyType.FAILED,
            isActive = false
        ),
        AutoReply(
            id = 3,
            title = "Offer Unavailable",
            message = "Offer unavailable. Please enter the correct amount",
            type = AutoReplyType.OFFER_UNAVAILABLE,
            isActive = true
        ),
    )

    AutoReplyScreenContent(
        autoReplies = autoReplies,
        onActiveStatusChanged = { _, _ -> },
        onEdit = {},
    )
}
