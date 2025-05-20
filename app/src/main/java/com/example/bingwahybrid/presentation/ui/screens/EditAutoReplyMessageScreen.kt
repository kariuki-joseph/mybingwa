package com.example.bingwahybrid.presentation.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.model.AutoReplyPlaceHolder
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import com.example.bingwahybrid.presentation.viewmodel.AutoReplyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAutoReplyMessageScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: AutoReplyViewModel = hiltViewModel(),
    autoReplyType: AutoReplyType,
) {
    val autoReplyMessage by viewModel.autoReplyMessage.collectAsState()
    val updateSuccess by viewModel.updateSuccess.collectAsState()
    val autoReplyPlaceHolders = AutoReplyPlaceHolder.allPlaceHolders()

    LaunchedEffect(autoReplyType) {
//        viewModel.getAutoReplyByType(autoReplyType)
    }

    LaunchedEffect(updateSuccess) {
        if (updateSuccess) {
            navController.popBackStack()
            viewModel.resetSuccessStatus()
        }
    }


    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Edit AutoReply Message") },
            navigationIcon = {
                IconButton(onClick = {
                    navController.popBackStack()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )
    }) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            EditAutoReplyMessageScreenContent(
                message = autoReplyMessage,
                autoReplyPlaceHolders = autoReplyPlaceHolders,
                onMessageChanged = { viewModel.onAutoReplyMessageChanged(it) },
                onSave = { viewModel.updateReplyMessage() }
            )
        }
    }
}

@Composable
private fun EditAutoReplyMessageScreenContent(
    message: String,
    autoReplyPlaceHolders: List<AutoReplyPlaceHolder>,
    onMessageChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .verticalScroll(scrollState)
    ) {
        Text(text = "PlaceHolders: ")
        Spacer(modifier = Modifier.height(8.dp))

        autoReplyPlaceHolders.forEach { placeholder ->
            Text(text = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                ) {
                    append(placeholder.key)
                }
                withStyle(
                    style = SpanStyle(
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp
                    )
                ) {
                    append(" - ${placeholder.description}")
                }
            })
        }

        Spacer(modifier = Modifier.height(16.dp))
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
private fun EditAutoReplyMessageScreenPreview() {
    val autoReplyPlaceHolders = listOf(
        AutoReplyPlaceHolder.FirstName,
        AutoReplyPlaceHolder.Surname,
        AutoReplyPlaceHolder.MpesaCode
    )
    EditAutoReplyMessageScreenContent(
        message = "Thank you for your purchase",
        autoReplyPlaceHolders = autoReplyPlaceHolders,
        onMessageChanged = {},
        onSave = {},
    )
}