package com.onebingwa.app.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.presentation.components.GlyphBadge
import com.onebingwa.app.presentation.components.GroupedDivider
import com.onebingwa.app.presentation.components.GroupedSurface
import com.onebingwa.app.presentation.components.SectionLabel

@Composable
fun SettingsScreen(
    onOpenAccessibilityGuide: () -> Unit,
    onOpenOffers: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val useSim2 by viewModel.useSim2.collectAsState()
    val processingMode by viewModel.processingMode.collectAsState()
    val needsAccessibilityGuide by viewModel.needsAccessibilityGuide.collectAsState()
    val message by viewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.load()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(needsAccessibilityGuide) {
        if (needsAccessibilityGuide) {
            viewModel.consumeAccessibilityGuide()
            onOpenAccessibilityGuide()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 12.dp, bottom = 20.dp),
        )

        SettingsGroup {
            SettingsNavRow(
                glyph = SettingsGlyph(Icons.Filled.LocalOffer, Color(0xFFFF9500)),
                title = "Offers",
                onClick = onOpenOffers,
            )
        }

        SettingsGroup(header = "SIM To Run USSD") {
            SettingsCheckRow(
                glyph = SettingsGlyph(Icons.Filled.SimCard, Color(0xFF007AFF)),
                title = "SIM 1",
                selected = !useSim2,
                onClick = { viewModel.selectUssdSim(1) },
                showDivider = true,
            )
            SettingsCheckRow(
                glyph = SettingsGlyph(Icons.Filled.SimCard, Color(0xFFAF52DE)),
                title = "SIM 2",
                selected = useSim2,
                onClick = { viewModel.selectUssdSim(2) },
            )
        }

        SettingsGroup(header = "Processing Mode") {
            SettingsCheckRow(
                glyph = SettingsGlyph(Icons.Filled.Bolt, Color(0xFFFFCC00)),
                title = "Express",
                selected = processingMode == ProcessingMode.EXPRESS,
                onClick = { viewModel.selectProcessingMode(ProcessingMode.EXPRESS) },
                showDivider = true,
            )
            SettingsCheckRow(
                glyph = SettingsGlyph(Icons.Filled.Tune, Color(0xFF5856D6)),
                title = "Advanced",
                selected = processingMode == ProcessingMode.ADVANCED,
                onClick = { viewModel.selectProcessingMode(ProcessingMode.ADVANCED) },
            )
        }

        SnackbarHost(hostState = snackbarHostState)
    }
}

private data class SettingsGlyph(
    val icon: ImageVector,
    val tint: Color,
)

@Composable
private fun SettingsGroup(
    header: String? = null,
    content: @Composable () -> Unit,
) {
    if (header != null) {
        SectionLabel(text = header)
    }
    GroupedSurface(content = content)
    Spacer(modifier = Modifier.height(28.dp))
}

@Composable
private fun SettingsNavRow(
    glyph: SettingsGlyph,
    title: String,
    onClick: () -> Unit,
) {
    SettingsRow(
        glyph = glyph,
        title = title,
        onClick = onClick,
        trailing = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(22.dp),
            )
        },
    )
}

@Composable
private fun SettingsCheckRow(
    glyph: SettingsGlyph,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    showDivider: Boolean = false,
) {
    SettingsRow(
        glyph = glyph,
        title = title,
        onClick = onClick,
        showDivider = showDivider,
        trailing = {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    )
}

@Composable
private fun SettingsRow(
    glyph: SettingsGlyph,
    title: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit,
    showDivider: Boolean = false,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlyphBadge(icon = glyph.icon, tint = glyph.tint)
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            )
            trailing()
        }
        if (showDivider) {
            GroupedDivider()
        }
    }
}
