package com.onebingwa.app.successpatterns.application.service

import com.onebingwa.app.successpatterns.application.enums.SyncResult
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigRepository
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigSource
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternFetchResult
import com.onebingwa.app.successpatterns.domain.model.SuccessPattern
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class SyncSuccessPatternConfigTest {

    @Test
    fun `304 not modified keeps local cache and reports already up to date`() = runTest {
        val local = config(version = 2)
        val repository = FakeRepository(local = local, storedEtag = "\"v2\"")
        val source = FakeSource(SuccessPatternFetchResult.NotModified)

        val result = SyncSuccessPatternConfig(source, repository).execute()

        assertEquals(SyncResult.AlreadyUpToDate(2), result)
        assertSame(local, repository.local)
        assertEquals("\"v2\"", repository.storedEtag)
        assertEquals(listOf("\"v2\""), source.requestedEtags)
    }

    @Test
    fun `updated body and etag are persisted when remote version is newer`() = runTest {
        val local = config(version = 1)
        val remote = config(version = 3)
        val repository = FakeRepository(local = local, storedEtag = "\"v1\"")
        val source = FakeSource(
            SuccessPatternFetchResult.Updated(config = remote, etag = "\"v3\""),
        )

        val result = SyncSuccessPatternConfig(source, repository).execute()

        assertEquals(SyncResult.Synchronized(3), result)
        assertSame(remote, repository.local)
        assertEquals("\"v3\"", repository.storedEtag)
    }

    @Test
    fun `stale or equal remote version keeps body but refreshes etag when provided`() = runTest {
        val local = config(version = 5)
        val remote = config(version = 4)
        val repository = FakeRepository(local = local, storedEtag = "\"old\"")
        val source = FakeSource(
            SuccessPatternFetchResult.Updated(config = remote, etag = "\"new\""),
        )

        val result = SyncSuccessPatternConfig(source, repository).execute()

        assertEquals(SyncResult.AlreadyUpToDate(5), result)
        assertSame(local, repository.local)
        assertEquals("\"new\"", repository.storedEtag)
    }

    @Test
    fun `first sync without local cache persists remote config`() = runTest {
        val remote = config(version = 1)
        val repository = FakeRepository(local = null, storedEtag = null)
        val source = FakeSource(
            SuccessPatternFetchResult.Updated(config = remote, etag = "\"v1\""),
        )

        val result = SyncSuccessPatternConfig(source, repository).execute()

        assertEquals(SyncResult.Synchronized(1), result)
        assertSame(remote, repository.local)
        assertEquals("\"v1\"", repository.storedEtag)
        assertNull(source.requestedEtags.single())
    }

    private fun config(version: Int): SuccessPatternConfig =
        SuccessPatternConfig.reconstitute(
            version = version,
            patterns = listOf(
                SuccessPattern(
                    id = "p-$version",
                    regex = "ok",
                    enabled = true,
                    priority = 0,
                ),
            ),
        )

    private class FakeSource(
        private val result: SuccessPatternFetchResult,
    ) : SuccessPatternConfigSource {
        val requestedEtags = mutableListOf<String?>()

        override suspend fun fetch(ifNoneMatch: String?): SuccessPatternFetchResult {
            requestedEtags += ifNoneMatch
            return result
        }
    }

    private class FakeRepository(
        var local: SuccessPatternConfig?,
        var storedEtag: String?,
    ) : SuccessPatternConfigRepository {
        override fun get(): SuccessPatternConfig? = local
        override fun getEtag(): String? = storedEtag
        override fun save(config: SuccessPatternConfig, etag: String?) {
            local = config
            if (etag != null) storedEtag = etag
        }
        override fun clear() {
            local = null
            storedEtag = null
        }
    }
}
