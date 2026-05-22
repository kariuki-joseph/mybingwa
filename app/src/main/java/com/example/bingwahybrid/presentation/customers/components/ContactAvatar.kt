package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.presentation.customers.utils.customerInitials
import com.example.bingwahybrid.presentation.customers.utils.isPhoneNumberDisplayName
import java.util.UUID

@Composable
fun ContactAvatar(
    name: String,
    phone: String,
    modifier: Modifier = Modifier,
) {
    val showPersonIcon = isPhoneNumberDisplayName(name, phone)

    Surface(
        modifier = modifier.size(44.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (showPersonIcon) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp),
                )
            } else {
                Text(
                    text = customerInitials(name),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactAvatarInitialsPreview() {
    ContactAvatar(name = "John Doe", phone = "0712345678")
}

@Preview(showBackground = true)
@Composable
private fun ContactAvatarPhonePreview() {
    ContactAvatar(
        name = "0712345678",
        phone = "0712345678",
    )
}
