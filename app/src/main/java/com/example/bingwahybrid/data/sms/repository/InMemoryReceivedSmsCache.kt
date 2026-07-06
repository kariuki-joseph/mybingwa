package com.example.bingwahybrid.data.sms.repository

import com.example.bingwahybrid.domain.sms.repository.ReceivedSmsCache
import java.util.ArrayDeque
import java.util.HashSet
import javax.inject.Inject

class InMemoryReceivedSmsCache @Inject constructor() : ReceivedSmsCache {
    private val order = ArrayDeque<String>(MAX_SIZE)
    private val fingerprints = HashSet<String>(MAX_SIZE)
    private val lock = Any()

    override suspend fun add(fingerprint: String): Boolean = synchronized(lock) {
        if (!fingerprints.add(fingerprint)) {
            return false
        }
        order.addLast(fingerprint)
        while (fingerprints.size > MAX_SIZE) {
            fingerprints.remove(order.removeFirst())
        }
        return true
    }

    override fun clear() = synchronized(lock) {
        order.clear()
        fingerprints.clear()
    }

    companion object {
        private const val MAX_SIZE = 200
    }
}
