package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CustomerInfoField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.secondary
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            trailingContent?.invoke()
        }
    }
}

@Composable
fun CustomerInfoPhoneField(
    phone: String,
    modifier: Modifier = Modifier,
) {
    val clipboardManager = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    CustomerInfoField(
        label = "Phone",
        value = phone,
        modifier = modifier,
        trailingContent = {
            IconButton(
                onClick = {
                    clipboardManager.setText(AnnotatedString(phone))
                    isCopied = true
                    scope.launch {
                        delay(2000)
                        isCopied = false
                    }
                },
            ) {
                Icon(
                    imageVector = if (isCopied) Icons.Filled.Check else Icons.Default.ContentCopy,
                    contentDescription = if (isCopied) "Copied" else "Copy phone number",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.secondary,
                )
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun CustomerInfoFieldPreview() {
    CustomerInfoField(label = "Name", value = "John Doe")
}

@Preview(showBackground = true)
@Composable
private fun CustomerInfoPhoneFieldPreview() {
    CustomerInfoPhoneField(phone = "0712345678")
}
