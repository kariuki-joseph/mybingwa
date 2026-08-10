package com.onebingwa.app.data.settings.repository

import com.onebingwa.app.data.local.dao.AuthorizedSenderDao
import com.onebingwa.app.data.features.mappers.toDomain
import com.onebingwa.app.data.devices.mappers.toDomain
import com.onebingwa.app.data.auth.mappers.toDomain
import com.onebingwa.app.data.auth.mappers.toEntity
import com.onebingwa.app.data.mappers.toDomain
import com.onebingwa.app.data.mappers.toEntity
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.offers.infrastructure.mapper.toEntity
import com.onebingwa.app.domain.sms.model.AuthorizedSender
import com.onebingwa.app.domain.settings.repository.AuthorizedSenderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AuthorizedSenderRepositoryImpl @Inject constructor(
    private val authorizedSenderDao: AuthorizedSenderDao
) : AuthorizedSenderRepository {
    override val authorizedSenders: Flow<List<AuthorizedSender>> =
        authorizedSenderDao.getAllAuthorizedSenders().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun addAuthorizedSender(sender: AuthorizedSender) {
        authorizedSenderDao.insert(sender.toEntity())
    }

    override suspend fun deleteSender(sender: AuthorizedSender) {
        authorizedSenderDao.delete(sender.toEntity())
    }

    override suspend fun isSenderAuthorized(sender: String): Boolean {
        return authorizedSenderDao.isSenderAuthorized(sender)
    }
}
