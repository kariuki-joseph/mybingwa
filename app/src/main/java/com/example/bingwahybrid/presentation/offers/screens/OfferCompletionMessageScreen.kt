package com.example.bingwahybrid.presentation.offers.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.domain.sms.utils.CompletionMessageMatcher
import com.example.bingwahybrid.domain.utils.SnackbarManager
import com.example.bingwahybrid.presentation.offers.viewmodel.OfferCompletionMessageViewModel
import com.example.bingwahybrid.presentation.ui.components.CustomButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferCompletionMessageScreen(
    offerId: UUID,
    navController: NavHostController,
    viewModel: OfferCompletionMessageViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val isCustomStrictModeEnabled by viewModel.isCustomStrictModeEnabled.collectAsState()
    val scope = rememberCoroutineScope()
    var textFieldValue by remember { mutableStateOf(TextFieldValue(state.completionMessage)) }

    LaunchedEffect(offerId) {
        viewModel.loadOffer(offerId)
    }

    LaunchedEffect(isCustomStrictModeEnabled) {
        if (!isCustomStrictModeEnabled) {
            navController.popBackStack()
        }
    }

    LaunchedEffect(offerId, state.isLoading) {
        if (!state.isLoading) {
            textFieldValue = TextFieldValue(state.completionMessage)
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { message ->
            SnackbarManager.showMessage(scope, message)
            viewModel.clearErrorMessage()
        }
    }

    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) {
            navController.popBackStack()
            viewModel.resetSaveSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Completion Message") },
                navigationIcon = {
                    IconButton(onClick = {
                        scope.launch {
                            withContext(Dispatchers.Main) {
                                navController.popBackStack()
                            }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { paddingValues ->
        OfferCompletionMessageContent(
            textFieldValue = textFieldValue,
            onTextFieldValueChange = { textFieldValue = it },
            isSaving = state.isSaving,
            isSaveEnabled = !state.isSaving && !state.isLoading,
            onSave = { viewModel.saveCompletionMessage(textFieldValue.text) },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .imePadding(),
        )
    }
}

@Composable
fun OfferCompletionMessageContent(
    textFieldValue: TextFieldValue,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    isSaving: Boolean,
    isSaveEnabled: Boolean,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var autoDetect by remember { mutableStateOf(true) }
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val colors = OutlinedTextFieldDefaults.colors()

    fun applyTextUpdate(updated: TextFieldValue) {
        val isPaste = abs(updated.text.length - textFieldValue.text.length) > 1
        val text = if (autoDetect && isPaste) {
            CompletionMessageMatcher.applyAutoDetectPlaceholders(updated.text)
        } else {
            updated.text
        }
        val selection = if (text == updated.text) {
            updated.selection
        } else {
            TextRange(text.length)
        }
        onTextFieldValueChange(TextFieldValue(text, selection))
    }

    LaunchedEffect(autoDetect) {
        if (autoDetect) {
            val replaced = CompletionMessageMatcher.applyAutoDetectPlaceholders(textFieldValue.text)
            if (replaced != textFieldValue.text) {
                onTextFieldValueChange(TextFieldValue(replaced, TextRange(replaced.length)))
            }
        }
    }

    val canSave = isSaveEnabled && CompletionMessageMatcher.hasPhonePlaceholder(textFieldValue.text)

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Enter the SMS that confirms this offer completed.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Completion message",
                style = MaterialTheme.typography.bodySmall,
                color = if (isFocused) {
                    colors.focusedLabelColor
                } else {
                    colors.unfocusedLabelColor
                },
                modifier = Modifier.padding(bottom = 4.dp),
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = OutlinedTextFieldDefaults.shape,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isFocused) {
                        colors.focusedIndicatorColor
                    } else {
                        colors.unfocusedIndicatorColor
                    },
                ),
                color = if (isFocused) {
                    colors.focusedContainerColor
                } else {
                    colors.unfocusedContainerColor
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    BasicTextField(
                        value = textFieldValue,
                        onValueChange = ::applyTextUpdate,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 96.dp)
                            .heightIn(min = 96.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                        ),
                        interactionSource = interactionSource,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Auto-detect",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 4.dp),
                        )
                        Switch(
                            checked = autoDetect,
                            onCheckedChange = { autoDetect = it },
                            modifier = Modifier.scale(0.8f),
                        )
                    }
                }
            }
            Text(
                text = "Placeholders: ${CompletionMessageMatcher.PHONE_PLACEHOLDER} = customer phone;  ${CompletionMessageMatcher.AMOUNT_PLACEHOLDER} = amounts e.g. Ksh.2.0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp),
            )
        }

        CustomButton(
            onClick = onSave,
            enabled = canSave,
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

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Completion Message Screen")
@Composable
private fun OfferCompletionMessageScreenPreview() {
    MaterialTheme {
        var textFieldValue by remember {
            mutableStateOf(
                TextFieldValue("You have successfully recommended @phone for Daily bundle")
            )
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Completion Message") },
                    navigationIcon = {
                        IconButton(onClick = {}) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    },
                )
            },
        ) { paddingValues ->
            OfferCompletionMessageContent(
                textFieldValue = textFieldValue,
                onTextFieldValueChange = { textFieldValue = it },
                isSaving = false,
                isSaveEnabled = true,
                onSave = {},
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Completion Message Screen — Saving")
@Composable
private fun OfferCompletionMessageScreenSavingPreview() {
    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Completion Message") },
                    navigationIcon = {
                        IconButton(onClick = {}) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    },
                )
            },
        ) { paddingValues ->
            OfferCompletionMessageContent(
                textFieldValue = TextFieldValue("You have successfully recommended @phone for Daily bundle"),
                onTextFieldValueChange = {},
                isSaving = true,
                isSaveEnabled = false,
                onSave = {},
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
            )
        }
    }
}
