package com.onebingwa.app.successpatterns.application.service

import com.onebingwa.app.successpatterns.application.enums.SyncResult
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigRepository
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncSuccessPatternConfig @Inject constructor(
    private val source: SuccessPatternConfigSource,
    private val repository: SuccessPatternConfigRepository,
) {
    suspend fun execute(): SyncResult {
        val remote = source.fetch()
        val local = repository.get()

        if (local != null && local.version >= remote.version) {
            return SyncResult.AlreadyUpToDate(local.version)
        }

        repository.save(remote)

        return SyncResult.Synchronized(remote.version)
    }
}
