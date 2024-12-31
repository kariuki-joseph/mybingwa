package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAutoReplyBottomSheet(
    scaffoldState: BottomSheetScaffoldState,
    message: String,
    onMessageChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    BottomSheetScaffold(
        scaffoldState = scaffoldState, sheetContent = {
            BottomSheetContent(
                message = message,
                onMessageChanged = onMessageChanged,
                onSave = onSave,
            )
        }, sheetPeekHeight = 500.dp
    ) {
        // Empty main content to allow bottom sheet to be displayed directly
    }
}

@Composable
private fun BottomSheetContent(
    message: String,
    onMessageChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .imePadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "PlaceHolders")
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = buildAnnotatedString {
            withStyle(style = SpanStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )){
                append("<firstName>")
            }
            withStyle(style = SpanStyle(
                fontStyle = FontStyle.Italic,
                fontSize = 12.sp
            )) {
                append(" - Customer's first name, ")
            }
            withStyle(style = SpanStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )){
                append("<surname>")
            }
            withStyle(style = SpanStyle(
                fontStyle = FontStyle.Italic,
                fontSize = 12.sp
            )) {
                append(" - Customer's surname, ")
            }
            withStyle(style = SpanStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )){
                append("<amount>")
            }
            withStyle(style = SpanStyle(
                fontStyle = FontStyle.Italic,
                fontSize = 12.sp
            )) {
                append(" - Amount paid by the customer")
            }
        })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = message,
            onValueChange = { onMessageChanged(it) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Sentences
            ),
            label = { Text("Reply Message") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 160.dp),
            textStyle = TextStyle(
                fontSize = 18.sp,
                lineHeight = 32.sp,
                )
        )
        Spacer(modifier = Modifier.height(16.dp))
        CustomButton(
            primary = true,
            onClick = {
                keyboardController?.hide()
                onSave()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Update",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun EditAutoReplyBottomSheetPreview(modifier: Modifier = Modifier) {
    BottomSheetContent(
        message = "Thank you for your purchase",
        onMessageChanged = {},
        onSave = {},
    )
}