package com.example.bingwahybrid

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Telephony
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.example.bingwahybrid.service.sms.SmsListener
import com.example.bingwahybrid.service.sms.SmsReceiver
import com.example.bingwahybrid.service.ussd.UssdInterface
import com.example.bingwahybrid.service.ussd.UssdService
import com.example.bingwahybrid.ui.components.CustomButton
import com.example.bingwahybrid.ui.navigation.NavGraph
import com.example.compose.BingwaHybridTheme

class MainActivity : ComponentActivity(), SmsListener {
    private lateinit var smsReceiver: SmsReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestPermissions(this)
        val ussdService: UssdInterface = UssdService(this)

        enableEdgeToEdge()
        setContent {
            BingwaHybridTheme {
                Surface (
                    modifier = Modifier
                        .fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(navController = navController)
                }
            }
        }

        smsReceiver = SmsReceiver(this, this)
        val filter = IntentFilter("android.provider.Telephony.SMS_RECEIVED")
        registerReceiver(smsReceiver, filter)
        Log.d("MainActivity", "onCreate: Registered receiver")

        // change default SMS app
        if (Telephony.Sms.getDefaultSmsPackage(this) != packageName) {
            val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
            intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, packageName)
            startActivity(intent)
        }

        // request sms permissions
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECEIVE_SMS)
            != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, arrayOf(
                android.Manifest.permission.RECEIVE_SMS,
                android.Manifest.permission.SEND_SMS,
                android.Manifest.permission.READ_SMS
            ), 2)
        }
    }

    // request necessary permissions
    private fun requestPermissions(activity: Activity) {
        if(ContextCompat.checkSelfPermission(activity, android.Manifest.permission.CALL_PHONE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            val permissions = arrayOf(
                android.Manifest.permission.CALL_PHONE,
                android.Manifest.permission.READ_SMS,
                android.Manifest.permission.READ_PHONE_STATE
            )
            activity.requestPermissions(permissions, 0)
        }
    }

    override fun onMessageReceived(message: String, sender: String, subscriptionId: Int) {
        Toast.makeText(this, "Sender: $sender\nMessage: $message\nSIM: $subscriptionId", Toast.LENGTH_LONG).show()
    }

    override fun onDestroy(){
        super.onDestroy()
        Log.d("MainActivity", "onDestroy: Unregistering receiver")
        unregisterReceiver(smsReceiver)
    }
}

