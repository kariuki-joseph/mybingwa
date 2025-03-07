package com.example.bingwahybrid.domain.usecase

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.view.inputmethod.InputMethodManager
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.repository.UssdStepsRepository
import javax.inject.Inject

private const val TAG = "AdvancedUssdUseCase"
class AdvancedUssdUseCase @Inject constructor(
    private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val ussdStepsRepository: UssdStepsRepository
) {
    operator fun invoke(ussd: String) {

        val steps = ussd.split("*", "#").filter { it.isNotEmpty() }
        ussdStepsRepository.addSteps(steps.drop(1))

        Log.d(TAG, "All Steps: ${ussdStepsRepository.getSteps().size}")
        val firstStep = "*${steps[0]}${Uri.encode("#")}"

        Log.d(TAG, "Dialing USSD code: $firstStep")
        val ussdIntent = Intent(Intent.ACTION_CALL)
        ussdIntent.data = Uri.parse("tel:$firstStep")
        ussdIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(ussdIntent)

        val inputMethodManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0)
    }
}