package com.example.bingwahybrid.testutil.fakes

import com.example.bingwahybrid.domain.settings.repository.AuthorizedSenderRepository
import com.example.bingwahybrid.domain.sms.model.AuthorizedSender
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAuthorizedSenderRepository : AuthorizedSenderRepository {
    private val senders = mutableSetOf<String>()
    private val _authorizedSenders = MutableStateFlow<List<AuthorizedSender>>(emptyList())

    override val authorizedSenders: Flow<List<AuthorizedSender>> = _authorizedSenders.asStateFlow()

    fun reset() {
        senders.clear()
        _authorizedSenders.value = emptyList()
    }

    fun authorize(phone: String) {
        senders.add(phone)
        _authorizedSenders.value = senders.mapIndexed { index, sender ->
            AuthorizedSender(id = index.toLong(), sender = sender)
        }
    }

    override suspend fun addAuthorizedSender(sender: AuthorizedSender) {
        authorize(sender.sender)
    }

    override suspend fun deleteSender(sender: AuthorizedSender) {
        senders.remove(sender.sender)
        _authorizedSenders.value = senders.mapIndexed { index, phone ->
            AuthorizedSender(id = index.toLong(), sender = phone)
        }
    }

    override suspend fun isSenderAuthorized(sender: String): Boolean = sender in senders
}
