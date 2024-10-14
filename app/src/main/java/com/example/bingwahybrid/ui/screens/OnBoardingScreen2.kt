package com.example.bingwahybrid.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bingwahybrid.data.enums.SettingKey
import com.example.bingwahybrid.data.models.SettingsViewModel
import com.example.bingwahybrid.ui.components.CustomButton

@Composable
fun OnBoardingScreen2(modifier: Modifier = Modifier, onNext: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        content = { innerPadding ->
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = "Setting up instructions",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Ensure you have your default SIM Card to process customer requests and the till SIM Card to receive payments",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.fillMaxSize()
                ) {
                    CustomButton(
                        text = "Next",
                        onClick = {
                            viewModel.saveSetting(SettingKey.KEY_ONBOARDED, "true")
                            onNext()
                        },
                        modifier = Modifier
                            .width(200.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewOnBoardingScreen2() {
    OnBoardingScreen2(onNext = {

    })
}