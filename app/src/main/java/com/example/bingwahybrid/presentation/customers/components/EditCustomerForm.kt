package com.example.bingwahybrid.presentation.customers.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.presentation.ui.components.CustomButton

@Composable
fun EditCustomerForm(
    displayCustomerName: String,
    customerPhone: String,
    deleteSuccess: Boolean,
    isLoading: Boolean,
    onCustomerNameChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
) {
    val scrollState = rememberScrollState()
    var showDeleteCustomerDialog by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(deleteSuccess) {
        if (deleteSuccess) {
            showDeleteCustomerDialog = false
        }
    }

    Column(
        modifier = Modifier
            .imePadding()
            .verticalScroll(scrollState)
    ) {
        OutlinedTextField(
            value = displayCustomerName,
            onValueChange = onCustomerNameChanged,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Words,
            ),
            label = { Text("Customer Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = customerPhone,
            readOnly = true,
            onValueChange = { },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            label = { Text("Customer Phone") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = { showDeleteCustomerDialog = true }) {
                Text(
                    text = "Delete Customer?",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.ExtraLight
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        CustomButton(
            primary = true,
            onClick = onSave,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Text(
                    text = "Update",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }

    DeleteCustomerConfirmationDialog(
        showDialog = showDeleteCustomerDialog,
        onConfirm = onDelete,
        onDismiss = {
            keyboardController?.hide()
            showDeleteCustomerDialog = false
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun EditCustomerFormPreview() {
    EditCustomerForm(
        displayCustomerName = "John Doe",
        customerPhone = "0712345678",
        deleteSuccess = false,
        isLoading = false,
        onCustomerNameChanged = {},
        onSave = {},
        onDelete = {},
    )
}
