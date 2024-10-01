// MainActivity.kt
package com.example.bingwahybrid

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Telephony
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.example.bingwahybrid.data.AppDatabase
import com.example.bingwahybrid.services.SmsReceiver
import com.example.bingwahybrid.services.SmsListenerImpl
import com.example.bingwahybrid.ui.navigation.NavGraph
import com.example.bingwahybrid.ui.viewmodel.HomeViewModel
import com.example.compose.BingwaHybridTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var database: AppDatabase
    @Inject lateinit var smsListener: SmsListenerImpl
    private val smsReceiver: SmsReceiver = SmsReceiver()
    private val homeViewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestSmsPermissions(this)
        requestCallPermissions(this)

        enableEdgeToEdge()
        setContent {
            BingwaHybridTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(navController = navController)
                }
            }
        }

        // Initialize SmsService and pass it as the listener to SmsReceiver
        smsListener.setViewModel(homeViewModel)
        smsReceiver.setMessageListener(smsListener)
        registerReceiver(smsReceiver, IntentFilter("android.provider.Telephony.SMS_RECEIVED"))

    }

    // Request necessary permissions
    private fun requestCallPermissions(activity: Activity) {
        if (ContextCompat.checkSelfPermission(activity, android.Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED) {
            val permissions = arrayOf(
                android.Manifest.permission.CALL_PHONE,
                android.Manifest.permission.READ_SMS,
                android.Manifest.permission.READ_PHONE_STATE
            )
            ActivityCompat.requestPermissions(activity, permissions, 0)
        }
    }

    private fun requestSmsPermissions(activity: Activity) {
        // Change default SMS app
        if (Telephony.Sms.getDefaultSmsPackage(activity) != packageName) {
            val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
            intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, packageName)
            startActivity(intent)
        }

        // Request SMS permissions
        if (ContextCompat.checkSelfPermission(activity, android.Manifest.permission.RECEIVE_SMS)
            != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(activity, arrayOf(
                android.Manifest.permission.RECEIVE_SMS,
                android.Manifest.permission.SEND_SMS,
                android.Manifest.permission.READ_SMS
            ), 2)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(smsReceiver)
    }
}