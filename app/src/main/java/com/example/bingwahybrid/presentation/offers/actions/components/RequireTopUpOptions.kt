package com.example.bingwahybrid.presentation.offers.actions.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun RequireTopUpOptions(
    requireTopUp: Boolean,
    topUpMessage: String,
    onRequireTopUpChange: (Boolean) -> Unit,
    onTopUpMessageChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onRequireTopUpChange(!requireTopUp) }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            Checkbox(
                checked = requireTopUp,
                onCheckedChange = onRequireTopUpChange,
            )
            Text(
                text = "Require top up",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        AnimatedVisibility(
            visible = requireTopUp,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            OutlinedTextField(
                value = topUpMessage,
                onValueChange = onTopUpMessageChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, bottom = 4.dp),
                label = { Text("Top up message") },
                placeholder = { Text("Optional SMS to send when top up is needed") },
                supportingText = {
                    Text("Leave blank to use the default message")
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                ),
                minLines = 2,
                maxLines = 4,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Render() {
    RequireTopUpOptions(
        requireTopUp = true,
        topUpMessage = "Top up message",
        onRequireTopUpChange = {},
        onTopUpMessageChange = {},
    )
}
