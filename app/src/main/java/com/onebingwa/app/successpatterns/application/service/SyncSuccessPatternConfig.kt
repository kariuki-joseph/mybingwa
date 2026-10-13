package com.onebingwa.app.successpatterns.application.service

import com.onebingwa.app.successpatterns.application.enums.SyncResult
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigRepository
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigSource
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternFetchResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncSuccessPatternConfig @Inject constructor(
    private val source: SuccessPatternConfigSource,
    private val repository: SuccessPatternConfigRepository,
) {
    suspend fun execute(): SyncResult {
        return when (val remote = source.fetch(repository.getEtag())) {
            SuccessPatternFetchResult.NotModified -> {
                val local = repository.get()
                SyncResult.AlreadyUpToDate(local?.version ?: 0)
            }

            is SuccessPatternFetchResult.Updated -> {
                val local = repository.get()
                if (local != null && local.version >= remote.config.version) {
                    if (remote.etag != null) {
                        repository.save(local, remote.etag)
                    }
                    return SyncResult.AlreadyUpToDate(local.version)
                }

                repository.save(remote.config, remote.etag)
                SyncResult.Synchronized(remote.config.version)
            }
        }
    }
}
