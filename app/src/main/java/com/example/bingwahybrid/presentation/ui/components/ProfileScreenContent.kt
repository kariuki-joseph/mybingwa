package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.R
import com.example.bingwahybrid.domain.model.Agent

@Composable
fun ProfileScreenContent(
    agent: Agent,
    onEditProfile: () -> Unit,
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
}

