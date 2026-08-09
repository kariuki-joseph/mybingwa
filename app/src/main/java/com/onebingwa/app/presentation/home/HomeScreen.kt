package com.onebingwa.app.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.presentation.components.PrimaryButton
import com.onebingwa.app.presentation.components.SecondaryButton
import com.onebingwa.app.presentation.components.UserAvatar
import com.onebingwa.app.presentation.components.agentDisplayName
import com.onebingwa.app.presentation.components.agentInitials
import com.onebingwa.app.presentation.theme.StatusRunning
import com.onebingwa.app.presentation.theme.StatusStopped

@Composable
fun HomeScreen(
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val agent by viewModel.agent.collectAsState()
    val airtimeBalance by viewModel.airtimeBalance.collectAsState()
    val isRefreshingBalance by viewModel.isRefreshingBalance.collectAsState()
    val centrifugoState by viewModel.centrifugoState.collectAsState()
    val centrifugoStatus by viewModel.centrifugoStatus.collectAsState()
    val isTogglingCentrifugo by viewModel.isTogglingCentrifugo.collectAsState()

    val firstName = agent?.firstName?.trim().orEmpty().ifBlank { "there" }
    val initials = agentInitials(agentDisplayName(agent?.firstName, agent?.lastName))
    val isCentrifugoConnected = centrifugoState == ConnectionState.CONNECTED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatar(
                initials = initials,
                size = 40.dp,
                onClick = onOpenProfile,
            )
            Text(
                text = "Hi, $firstName",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(16.dp),
                )
                .padding(16.dp),
        ) {
            Text(
                text = "AIRTIME",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formatBalance(airtimeBalance),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = if (isRefreshingBalance) "Refreshing…" else "Refresh",
                onClick = viewModel::refreshBalance,
                loading = isRefreshingBalance,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(16.dp),
                )
                .padding(16.dp),
        ) {
            Text(
                text = "REALTIME",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            when (centrifugoState) {
                                ConnectionState.CONNECTED -> StatusRunning
                                ConnectionState.CONNECTING -> Color(0xFFF59E0B)
                                ConnectionState.ERROR -> MaterialTheme.colorScheme.error
                                ConnectionState.DISCONNECTED -> StatusStopped
                            },
                        ),
                )
                Text(
                    text = centrifugoStatus,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = agent?.id?.let { "Channel: notifications:$it" } ?: "Channel: notifications:…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (isCentrifugoConnected || centrifugoState == ConnectionState.CONNECTING) {
                SecondaryButton(
                    text = when {
                        isTogglingCentrifugo -> "Disconnecting…"
                        centrifugoState == ConnectionState.CONNECTING -> "Connecting…"
                        else -> "Disconnect"
                    },
                    onClick = viewModel::toggleCentrifugo,
                    loading = isTogglingCentrifugo,
                )
            } else {
                PrimaryButton(
                    text = if (isTogglingCentrifugo) "Connecting…" else "Connect",
                    onClick = viewModel::toggleCentrifugo,
                    loading = isTogglingCentrifugo,
                )
            }
        }
    }
}

private fun formatBalance(raw: String): String {
    val value = raw.trim()
    if (value.isEmpty() || value == "—") return "—"
    return if (value.startsWith("Ksh", ignoreCase = true) || value.startsWith("KES", ignoreCase = true)) {
        value
    } else {
        "Ksh $value"
    }
}
