package com.onebingwa.app.transactions.application.ports.inbound

import com.onebingwa.app.transactions.domain.repository.TransactionRepository

/**
 * Feature-facing port for transaction persistence/commands.
 * [TransactionRepository] is the concrete contract; inject this alias at feature boundaries.
 */
typealias TransactionsPort = TransactionRepository
