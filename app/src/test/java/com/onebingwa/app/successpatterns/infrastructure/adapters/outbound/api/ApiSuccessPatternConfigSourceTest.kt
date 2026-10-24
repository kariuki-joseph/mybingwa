package com.onebingwa.app.successpatterns.infrastructure.adapters.outbound.api

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.response.ApiResponse
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternFetchResult
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternConfigDto
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternItemDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.Headers
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class ApiSuccessPatternConfigSourceTest {

    private val api = mockk<ApiService>()
    private val source = ApiSuccessPatternConfigSource(api)

    @Test
    fun `sends If-None-Match and maps 200 body plus ETag`() = runTest {
        val dto = SuccessPatternConfigDto(
            version = 2,
            patterns = listOf(
                SuccessPatternItemDto(
                    id = "p1",
                    regex = "purchased",
                    enabled = true,
                    priority = 1,
                    offerCodes = listOf("DATA"),
                ),
            ),
        )
        coEvery { api.getSuccessPatterns(ifNoneMatch = "\"v1\"") } returns Response.success(
            ApiResponse(success = true, message = "ok", data = dto),
            Headers.headersOf("ETag", "\"v2\""),
        )

        val result = source.fetch("\"v1\"")

        val updated = result as SuccessPatternFetchResult.Updated
        assertEquals(2, updated.config.version)
        assertEquals("\"v2\"", updated.etag)
        assertEquals(1, updated.config.patterns.size)
        coVerify(exactly = 1) { api.getSuccessPatterns(ifNoneMatch = "\"v1\"") }
    }

    @Test
    fun `304 not modified is not an error`() = runTest {
        val raw = okhttp3.Response.Builder()
            .request(Request.Builder().url("https://example.test/api/v1/success-patterns").build())
            .protocol(Protocol.HTTP_1_1)
            .code(304)
            .message("Not Modified")
            .body("".toResponseBody(null))
            .build()
        coEvery { api.getSuccessPatterns(ifNoneMatch = "\"v2\"") } returns Response.error(
            "".toResponseBody("text/plain".toMediaType()),
            raw,
        )

        val result = source.fetch("\"v2\"")

        assertTrue(result is SuccessPatternFetchResult.NotModified)
    }

    @Test
    fun `non-success responses throw`() = runTest {
        coEvery { api.getSuccessPatterns(ifNoneMatch = null) } returns Response.error(
            500,
            """{"success":false,"message":"boom"}""".toResponseBody("application/json".toMediaType()),
        )

        try {
            source.fetch(null)
            throw AssertionError("expected exception")
        } catch (e: Exception) {
            assertTrue(e.message!!.contains("boom") || e.message!!.contains("Failed"))
        }
    }
}
