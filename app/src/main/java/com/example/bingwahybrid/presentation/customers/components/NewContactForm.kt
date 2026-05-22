package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.presentation.customers.viewmodel.NewContactViewModel
import com.example.bingwahybrid.presentation.ui.components.CustomButton

@Composable
fun NewContactForm(
    name: String,
    phone: String,
    isSaving: Boolean,
    onNameChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPhoneValid = phone.length == NewContactViewModel.PHONE_DIGIT_LIMIT &&
        phone.all { it.isDigit() }
    val canSave = name.isNotBlank() && isPhoneValid && !isSaving
    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding(),
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChanged,
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Words,
            ),
            enabled = !isSaving,
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { input ->
                if (input.length <= NewContactViewModel.PHONE_DIGIT_LIMIT && input.all { it.isDigit() }) {
                    onPhoneChanged(input)
                }
            },
            label = { Text("Phone") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = {
                Text("${phone.length}/${NewContactViewModel.PHONE_DIGIT_LIMIT} digits")
            },
            enabled = !isSaving,
        )
        Spacer(modifier = Modifier.height(24.dp))
        CustomButton(
            primary = true,
            enabled = canSave,
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (isSaving) {
                CircularProgressIndicator()
            } else {
                Text(
                    text = "Save",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NewContactFormPreview() {
    NewContactForm(
        name = "Jane Doe",
        phone = "0712345678",
        isSaving = false,
        onNameChanged = {},
        onPhoneChanged = {},
        onSave = {},
    )
}
