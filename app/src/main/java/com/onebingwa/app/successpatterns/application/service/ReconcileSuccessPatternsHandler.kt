package com.onebingwa.app.successpatterns.application.service

import android.util.Log
import com.onebingwa.app.successpatterns.application.ports.inbound.ReconcileSuccessPatterns
import com.onebingwa.app.successpatterns.application.ports.outbound.JoinedClusterOfferScope
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigRepository
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigSource
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternFetchResult
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SuccessPatternReconcile"

@Singleton
class ReconcileSuccessPatternsHandler @Inject constructor(
    private val source: SuccessPatternConfigSource,
    private val repository: SuccessPatternConfigRepository,
    private val joinedOffers: JoinedClusterOfferScope,
) : ReconcileSuccessPatterns {
    private val gate = Mutex()

    override suspend fun execute() {
        gate.withLock {
            if (!joinedOffers.hasJoinedClusters()) {
                if (repository.get() != null || repository.getEtag() != null) {
                    repository.clear()
                }
                Log.d(TAG, "Skip success-pattern reconcile — no joined clusters")
                return
            }

            when (val remote = source.fetch(repository.getEtag())) {
                SuccessPatternFetchResult.NotModified -> Unit

                is SuccessPatternFetchResult.Updated -> {
                    val local = repository.get()
                    if (local != null && local.version >= remote.config.version) {
                        if (!remote.etag.isNullOrBlank() && remote.etag != repository.getEtag()) {
                            repository.save(local, remote.etag)
                        }
                        return
                    }

                    val filtered = remote.config.applicableTo(joinedOffers.offerCodes())
                    if (same(local, filtered) && repository.getEtag() == remote.etag) {
                        return
                    }
                    repository.save(filtered, remote.etag)
                    Log.i(
                        TAG,
                        "Saved success patterns version=${filtered.version} count=${filtered.patterns.size}",
                    )
                }
            }
        }
    }

    private fun same(local: SuccessPatternConfig?, filtered: SuccessPatternConfig): Boolean {
        if (local == null) return false
        return local.version == filtered.version && local.patterns == filtered.patterns
    }
}
