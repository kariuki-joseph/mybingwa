package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.R
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.navigation.Route
import com.example.bingwahybrid.presentation.viewmodel.ProfileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController? = null,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val scope = rememberCoroutineScope()

    val agent by viewModel.agent.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }
    val isLoggingOut by viewModel.isLoggingOut.collectAsState()
    val logoutSuccess by viewModel.logoutSuccess.collectAsState()

        LaunchedEffect(logoutSuccess) {
            if (logoutSuccess) {
                showLogoutDialog = false
                SnackbarManager.showMessage(scope, "Logout Success")
                withContext(Dispatchers.Main){
                    navController?.navigate(Route.Login.name){
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Profile") }, navigationIcon = {
            IconButton(onClick = { navController?.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        })
    }) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            agent?.let { agent ->
                ProfileScreenContent(
                    agent = agent,
                    onEditProfile = { navController?.navigate(Route.EditProfile.name) },
                    onViewSubscriptions = { navController?.navigate(Route.MySubscription.name) },
                    onLogout = {
                        showLogoutDialog = true
                    },
                )
            }

            LogoutConfirmationDialog(
                showDialog = showLogoutDialog,
                isLoggingOut = isLoggingOut,
                onConfirm = { viewModel.logout() },
                onDismiss = { showLogoutDialog = false }
            )
        }
    }
}

@Composable
fun ProfileScreenContent(
    agent: Agent,
    onEditProfile: () -> Unit,
    onViewSubscriptions: () -> Unit,
    onLogout: () -> Unit,
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.profile),
            contentDescription = "Profile Picture",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
        )

        Text(
            text = agent.firstName + " " + agent.lastName,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 16.dp)
        )

    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(text = "Edit Profile", style = MaterialTheme.typography.bodyMedium.copy(
        fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline
    ), modifier = Modifier
        .clickable { onEditProfile() }
        .padding(16.dp))
    HorizontalDivider()
    Spacer(modifier = Modifier.height(8.dp))
    ProfileItem(Icons.Outlined.Subscriptions,
        "Subscription",
        onClick = { onViewSubscriptions() })
    ProfileItem(Icons.AutoMirrored.Outlined.Logout, "Logout", onClick = onLogout)

}

@Composable
fun ProfileItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(modifier = Modifier
        .fillMaxWidth()
        .clickable { onClick() }
        .padding(16.dp)) {
        Icon(icon, contentDescription = title)
        Text(text = title, modifier = Modifier.padding(start = 16.dp))
    }
}


@Composable
fun LogoutConfirmationDialog(
    showDialog: Boolean,
    isLoggingOut: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = "Confirm Logout")
            },
            text = {
                Text(text = "Are you sure you want to log out?")
            },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(text = if (isLoggingOut) "Logging out.." else "Log out")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}


@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    val agent: Agent = Agent(
        id = UUID.randomUUID(),
        firstName = "John",
        lastName = "Doe",
        phoneNumber = "0712345678",
        email = "john.doe@example.com",
        pin = "1234"
    )
    ProfileScreenContent(
        agent = agent,
        onEditProfile = {},
        onViewSubscriptions = {},
        onLogout = {},
    )
}