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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.bingwahybrid.data.AppDatabase
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.services.SmsReceiver
import com.example.bingwahybrid.services.SmsService
import com.example.bingwahybrid.ui.navigation.NavGraph
import com.example.bingwahybrid.ui.viewmodel.HomeViewModel
import com.example.bingwahybrid.ui.viewmodel.HomeViewModelFactory
import com.example.compose.BingwaHybridTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var database: AppDatabase
    private lateinit var smsReceiver: SmsReceiver
    private lateinit var homeViewModel: HomeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize the database
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "bingwa_hybrid_database"
        ).build()

        // Initialize ViewModels
        val transactionRepository = TransactionRepository(database.transactionDao())
        val homeViewModelFactory = HomeViewModelFactory(transactionRepository)
        homeViewModel = ViewModelProvider(this, homeViewModelFactory).get(HomeViewModel::class.java)

        // Load initial transactions
        CoroutineScope(Dispatchers.IO).launch {
            val initialTransactions = database.transactionDao().getAllTransactions()
            homeViewModel.setInitialTransactions(initialTransactions)
        }

        // Check and insert default offers
        CoroutineScope(Dispatchers.IO).launch {
            val offerDao = database.offerDao()
            val offers = offerDao.getAllOffers()
            if (offers.isEmpty()) {
                val defaultOffers = listOf(
                    Offer(id = 0, name = "Offer 1", ussdCode = "*123#", price = 1, validity = "1 day"),
                    Offer(id = 0, name = "Offer 9", ussdCode = "*124#", price = 9, validity = "7 days"),
                    Offer(id = 0, name = "Offer 10", ussdCode = "*125#", price = 10, validity = "30 days")
                )
                offerDao.insertAll(defaultOffers)
            }
        }

        requestPermissions(this)

        enableEdgeToEdge()
        setContent {
            BingwaHybridTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(navController = navController, database = database)
                }
            }
        }

        // Initialize SmsService and pass it as the listener to SmsReceiver
        val smsService = SmsService(this, homeViewModel)
        smsReceiver = SmsReceiver(smsService)
        val filter = IntentFilter("android.provider.Telephony.SMS_RECEIVED")
        registerReceiver(smsReceiver, filter)

        // Change default SMS app
        if (Telephony.Sms.getDefaultSmsPackage(this) != packageName) {
            val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
            intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, packageName)
            startActivity(intent)
        }

        // Request SMS permissions
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECEIVE_SMS)
            != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, arrayOf(
                android.Manifest.permission.RECEIVE_SMS,
                android.Manifest.permission.SEND_SMS,
                android.Manifest.permission.READ_SMS
            ), 2)
        }
    }

    // Request necessary permissions
    private fun requestPermissions(activity: Activity) {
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

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(smsReceiver)
    }
}