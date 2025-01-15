package com.example.bingwahybrid.domain.services

import android.util.Log
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.exception.InvalidMessageFormatException
import com.example.bingwahybrid.domain.exception.RecommendationTimedOutException
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.usecase.CreateSmsTransactionUseCase
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.usecase.FormatUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetLastTransactionForCustomerUseCase
import com.example.bingwahybrid.domain.usecase.GetOfferByPriceUseCase
import com.example.bingwahybrid.domain.usecase.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.usecase.IncrementCustomerBalanceUseCase
import com.example.bingwahybrid.domain.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.usecase.ValidateMessageUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
private const val TAG = "SmsProcessor"
class SmsProcessor @Inject constructor(
    private val validateMessageUseCase: ValidateMessageUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val getOfferByPriceUseCase: GetOfferByPriceUseCase,
    private val createSmsTransactionUseCase: CreateSmsTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val formatUssdUseCase: FormatUssdUseCase,
    private val incrementCustomerBalanceUseCase: IncrementCustomerBalanceUseCase,
    private val prefsRepository: PrefsRepository,
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
    private val getLastTransactionForCustomerUseCase: GetLastTransactionForCustomerUseCase
) {
    fun processMessage(message: String, sender: String, simSlot: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                validateMessageUseCase(message, sender, simSlot)
                val sms = extractMessageDetailsUseCase(message)
                val customer = getOrCreateCustomerUseCase(sms.senderPhone, sms.senderName)
                val offer = getOfferByPriceUseCase(sms.amount)

                if(!prefsRepository.isAppActive()){
                    val transaction = Transaction(
                        id = UUID.randomUUID(),
                        amount = sms.amount,
                        time = sms.time,
                        mpesaMessage = sms.message,
                        responseMessage = "",
                        customer = customer,
                        offer = offer,
                    )
                    sendAutoReplyMessageUseCase(transaction, AutoReplyType.OUT_OF_SERVICE)
                    return@launch
                }

                val transaction = createSmsTransactionUseCase(customer, offer, sms)

                if (offer == null) {
                    incrementCustomerBalanceUseCase(customer, sms.amount)
                    sendAutoReplyMessageUseCase(transaction, AutoReplyType.OFFER_UNAVAILABLE)
                }

                offer?.let {
                    val ussdCode = formatUssdUseCase(it.ussdCode, sms.senderPhone)
                    dialUssdUseCase(ussdCode, transaction.id.toString())
                }

            } catch (e: RecommendationTimedOutException){
                Log.e(TAG, e.message, e)
                processRecommendationTimeoutMessage(e.phoneNumber)
            }
            catch (e: InvalidMessageFormatException) {
                println("Invalid message format: ${e.message}")
            } catch (e: Exception) {
                println("Error: ${e.message}")
            }
        }
    }

   private fun processRecommendationTimeoutMessage(phoneNumber: String){
       CoroutineScope(Dispatchers.IO).launch {
           val customer = getOrCreateCustomerUseCase(phoneNumber, "AlreadyRecommendedCustomer" )
           val transaction = getLastTransactionForCustomerUseCase(customer)
           if(transaction == null) {
               Log.d(TAG, "Last transaction for customer ${customer.name} not found")
               return@launch
           }

           if(transaction.status != TransactionStatus.FAILED){
               Log.d(TAG, "Last transaction status was ${transaction.status} but expected ${TransactionStatus.FAILED}. Aborting")
               return@launch
           }

           transaction.offer?.let {
               val ussdCode = formatUssdUseCase(it.ussdCode, transaction.customer.phone)
               dialUssdUseCase(ussdCode, transaction.id.toString())
           }
       }
    }
}