package com.onebingwa.app.worker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QrParserTest {
    private val valid =
        """{"v":1,"u":"https://api.onebingwa.com/api/v1/cluster-enrollments","t":"7f2a9c1b.0Kq8vR1nYw3hT5uE2pL9sA7cD4fG6jM"}"""

    @Test
    fun `parses v u t payload`() {
        val qr = QrParser.parse(valid)
        assertEquals(1, qr.v)
        assertEquals("https://api.onebingwa.com/api/v1/cluster-enrollments", qr.u)
        assertEquals("7f2a9c1b.0Kq8vR1nYw3hT5uE2pL9sA7cD4fG6jM", qr.t)
        assertEquals(
            "https://api.onebingwa.com/api/v1/cluster-enrollments/7f2a9c1b.0Kq8vR1nYw3hT5uE2pL9sA7cD4fG6jM",
            qr.previewUrl(),
        )
    }

    @Test
    fun `rejects payloads with extra keys`() {
        val raw =
            """{"v":1,"u":"https://api.example/api/v1/cluster-enrollments","t":"7f2a9c1b.abc","scopes":["devices:worker"]}"""
        assertThrows(QrParseException::class.java) { QrParser.parse(raw) }
    }

    @Test
    fun `rejects payloads that contain a credential`() {
        val raw =
            """{"v":1,"u":"https://api.example/api/v1/cluster-enrollments","t":"7f2a9c1b.abc","credential":"dk_test_abc_secret"}"""
        assertThrows(QrParseException::class.java) { QrParser.parse(raw) }
    }

    @Test
    fun `rejects clusterId groupId namespace deviceId and webhookUrl in the QR`() {
        listOf(
            """{"v":1,"u":"https://api.example/cluster-enrollments","t":"7f2a9c1b.abc","clusterId":"uuid"}""",
            """{"v":1,"u":"https://api.example/cluster-enrollments","t":"7f2a9c1b.abc","groupId":"uuid"}""",
            """{"v":1,"u":"https://api.example/cluster-enrollments","t":"7f2a9c1b.abc","namespace":"uuid"}""",
            """{"v":1,"u":"https://api.example/cluster-enrollments","t":"7f2a9c1b.abc","deviceId":"uuid"}""",
            """{"v":1,"u":"https://api.example/cluster-enrollments","t":"7f2a9c1b.abc","webhookUrl":"https://x"}""",
        ).forEach { raw ->
            assertThrows(QrParseException::class.java) { QrParser.parse(raw) }
        }
    }

    @Test
    fun `rejects a device key embedded in t`() {
        val raw =
            """{"v":1,"u":"https://api.example/api/v1/cluster-enrollments","t":"dk_live_secret"}"""
        assertThrows(QrParseException::class.java) { QrParser.parse(raw) }
    }

    @Test
    fun `decodes base64 encoded portal QR payload`() {
        val encoded = java.util.Base64.getEncoder().encodeToString(valid.toByteArray())
        val qr = QrParser.parse(encoded)
        assertEquals(1, qr.v)
        assertEquals("https://api.onebingwa.com/api/v1/cluster-enrollments", qr.u)
        assertEquals("7f2a9c1b.0Kq8vR1nYw3hT5uE2pL9sA7cD4fG6jM", qr.t)
    }

    @Test
    fun `decodes url-safe base64 without padding`() {
        val encoded = java.util.Base64.getUrlEncoder().withoutPadding()
            .encodeToString(valid.toByteArray())
        val qr = QrParser.parse(encoded)
        assertEquals("7f2a9c1b.0Kq8vR1nYw3hT5uE2pL9sA7cD4fG6jM", qr.t)
    }

    @Test
    fun `accepts a nested JSON string the portal might encode`() {
        val quoted = com.google.gson.Gson().toJson(valid)
        val qr = QrParser.parse(quoted)
        assertEquals("7f2a9c1b.0Kq8vR1nYw3hT5uE2pL9sA7cD4fG6jM", qr.t)
    }

    @Test
    fun `naked join token uses the API base cluster-enrollments path`() {
        val qr = QrParser.parse(
            "7f2a9c1b.0Kq8vR1nYw3hT5uE2pL9sA7cD4fG6jM",
            "http://localhost:3000/api/v1/",
        )
        assertEquals("http://localhost:3000/api/v1/cluster-enrollments", qr.u)
    }

    @Test
    fun `connect enrollment url is detected as connect`() {
        val qr = QrParser.parse(
            """{"v":1,"u":"https://api.onebingwa.com/api/v1/connect-enrollments","t":"7f2a9c1b.0Kq8vR1nYw3hT5uE2pL9sA7cD4fG6jM"}""",
        )
        assertEquals(true, qr.isConnect())
        assertEquals(false, QrParser.parse(valid).isConnect())
    }

    @Test
    fun `rejects non-join payloads that are not v u t`() {
        listOf(
            "https://api.example/pairing",
            """{"hello":"world"}""",
            """{"v":1,"token":"7f2a9c1b.abc"}""",
            """{"u":"https://api.example/cluster-enrollments"}""",
            """{"apiKey":"dk_test_secret","u":"https://api.example/cluster-enrollments","t":"7f2a9c1b.abc"}""",
        ).forEach { raw ->
            assertThrows(QrParseException::class.java) { QrParser.parse(raw) }
        }
    }
}
