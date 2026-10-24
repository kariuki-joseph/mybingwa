package com.onebingwa.app.successpatterns.application.service

import com.onebingwa.app.successpatterns.application.ports.outbound.JoinedClusterOfferScope
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigRepository
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigSource
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternFetchResult
import com.onebingwa.app.successpatterns.domain.model.SuccessPattern
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

class ReconcileSuccessPatternsHandlerTest {

    @Test
    fun `no joined clusters skips the poll and clears the local document`() = runTest {
        val repository = FakeRepository(
            local = config(
                pattern("global", "ok"),
                pattern("bundle", "bundle-ok", offerCodes = listOf("sms_bundle")),
            ),
            storedEtag = "\"4\"",
        )
        val remote = FakeSource(SuccessPatternFetchResult.NotModified)
        val scope = FakeScope(joined = false, codes = setOf("sms_bundle"))

        handler(remote, repository, scope).execute()

        assertNull(repository.local)
        assertNull(repository.storedEtag)
        assertEquals(0, repository.saves)
        assertEquals(emptyList<String?>(), remote.requestedEtags)
    }

    @Test
    fun `200 replaces the local document with joined-cluster patterns in one save`() = runTest {
        val remoteConfig = config(
            pattern("global", "ok"),
            pattern("bundle", "bundle-ok", offerCodes = listOf("sms_bundle")),
            pattern("other", "other-ok", offerCodes = listOf("foreign_offer")),
        )
        val repository = FakeRepository()
        val remote = FakeSource(
            SuccessPatternFetchResult.Updated(config = remoteConfig, etag = "\"5\""),
        )
        val scope = FakeScope(joined = true, codes = setOf("sms_bundle"))

        handler(remote, repository, scope).execute()

        assertEquals("\"5\"", repository.storedEtag)
        assertEquals(4, repository.local?.version)
        assertEquals(listOf("global", "bundle"), repository.local?.patterns?.map { it.id })
        assertEquals(1, repository.saves)
        assertNull(remote.requestedEtags.single())
    }

    @Test
    fun `304 leaves the local document untouched`() = runTest {
        val local = config(
            pattern("global", "ok"),
            pattern("bundle", "bundle-ok", offerCodes = listOf("sms_bundle")),
        )
        val repository = FakeRepository(local = local, storedEtag = "\"4\"")
        val remote = FakeSource(SuccessPatternFetchResult.NotModified)
        val scope = FakeScope(joined = true, codes = setOf("sms_bundle", "gift_sms"))

        handler(remote, repository, scope).execute()

        assertEquals(listOf("global", "bundle"), repository.local?.patterns?.map { it.id })
        assertEquals("\"4\"", repository.storedEtag)
        assertEquals(0, repository.saves)
        assertEquals(listOf("\"4\""), remote.requestedEtags)
    }

    @Test
    fun `reconciling the same etag twice does not write again`() = runTest {
        val remoteConfig = config(
            pattern("bundle", "bundle-ok", offerCodes = listOf("SMS_BUNDLE")),
        )
        val repository = FakeRepository()
        val remote = FakeSource(
            SuccessPatternFetchResult.Updated(config = remoteConfig, etag = "\"2\""),
        )
        val scope = FakeScope(joined = true, codes = setOf("sms_bundle"))
        val reconcile = handler(remote, repository, scope)

        reconcile.execute()
        remote.result = SuccessPatternFetchResult.NotModified
        reconcile.execute()

        assertEquals(1, repository.saves)
        assertEquals(listOf("bundle"), repository.local?.patterns?.map { it.id })
        assertEquals(listOf(null, "\"2\""), remote.requestedEtags)
    }

    @Test
    fun `fetch errors leave the local document in place`() = runTest {
        val existing = config(pattern("bundle", "bundle-ok", offerCodes = listOf("sms_bundle")))
        val repository = FakeRepository(local = existing, storedEtag = "\"2\"")
        val remote = FakeSource(SuccessPatternFetchResult.NotModified)
        remote.error = IllegalStateException("network")
        val scope = FakeScope(joined = true, codes = setOf("sms_bundle"))

        try {
            handler(remote, repository, scope).execute()
            fail("expected fetch failure")
        } catch (e: IllegalStateException) {
            assertEquals("network", e.message)
        }

        assertEquals(listOf("bundle"), repository.local?.patterns?.map { it.id })
        assertEquals("\"2\"", repository.storedEtag)
        assertEquals(0, repository.saves)
    }

    private fun handler(
        source: FakeSource,
        repository: FakeRepository,
        scope: FakeScope,
    ) = ReconcileSuccessPatternsHandler(
        source = source,
        repository = repository,
        joinedOffers = scope,
    )

    private fun config(vararg patterns: SuccessPattern): SuccessPatternConfig =
        SuccessPatternConfig.reconstitute(version = 4, patterns = patterns.toList())

    private fun pattern(
        id: String,
        regex: String,
        offerCodes: List<String> = emptyList(),
    ) = SuccessPattern(
        id = id,
        regex = regex,
        enabled = true,
        priority = 0,
        offerCodes = offerCodes,
    )

    private class FakeScope(
        var joined: Boolean,
        var codes: Set<String>,
    ) : JoinedClusterOfferScope {
        override fun hasJoinedClusters(): Boolean = joined
        override suspend fun offerCodes(): Set<String> = codes
    }

    private class FakeSource(
        var result: SuccessPatternFetchResult,
    ) : SuccessPatternConfigSource {
        val requestedEtags = mutableListOf<String?>()
        var error: Exception? = null

        override suspend fun fetch(ifNoneMatch: String?): SuccessPatternFetchResult {
            requestedEtags += ifNoneMatch
            error?.let { throw it }
            return result
        }
    }

    private class FakeRepository(
        var local: SuccessPatternConfig? = null,
        var storedEtag: String? = null,
    ) : SuccessPatternConfigRepository {
        var saves: Int = 0

        override fun get(): SuccessPatternConfig? = local
        override fun getEtag(): String? = storedEtag

        override fun save(config: SuccessPatternConfig, etag: String?) {
            saves += 1
            local = config
            if (etag != null) storedEtag = etag
        }

        override fun clear() {
            local = null
            storedEtag = null
        }
    }
}
