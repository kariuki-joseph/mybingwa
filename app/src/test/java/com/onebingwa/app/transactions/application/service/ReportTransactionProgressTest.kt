package com.onebingwa.app.transactions.application.service

import com.onebingwa.app.devices.application.ports.outbound.DeviceLocalStorePort
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.application.ports.outbound.StaleAssignmentException
import com.onebingwa.app.transactions.application.ports.outbound.TransactionProgressPort
import com.onebingwa.app.transactions.domain.model.Transaction
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.UUID

class ReportTransactionProgressTest {

    private val remoteId = UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa")
    private val clusterId = UUID.fromString("bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb")
    private val deviceId = UUID.fromString("cccccccc-cccc-4ccc-8ccc-cccccccccccc")

    @Test
    fun `maps local statuses to API statuses`() {
        assertEquals("scheduled", ReportTransactionProgress.mapStatus(TransactionStatus.SCHEDULED)?.apiStatus)
        assertEquals("running", ReportTransactionProgress.mapStatus(TransactionStatus.PROCESSING)?.apiStatus)
        assertEquals("succeeded", ReportTransactionProgress.mapStatus(TransactionStatus.SUCCESS)?.apiStatus)
        assertEquals(
            "succeeded",
            ReportTransactionProgress.mapStatus(TransactionStatus.PENDING_AWAITING_COMMISSION)?.apiStatus,
        )
        assertEquals("failed", ReportTransactionProgress.mapStatus(TransactionStatus.FAILED)?.apiStatus)
        assertEquals("cancelled", ReportTransactionProgress.mapStatus(TransactionStatus.PAUSED)?.apiStatus)
        assertNull(ReportTransactionProgress.mapStatus(TransactionStatus.UNMATCHED))
    }

    @Test
    fun `skips report when remoteTransactionId is null`() = runTest {
        val port = RecordingPort()
        val reporter = ReportTransactionProgress(port, FakeDeviceStore(null))
        val local = Transaction.create(namespace = "local-only", type = TransactionType.TILL)

        reporter.reportStatus(local.copy(status = TransactionStatus.PROCESSING))

        assertEquals(0, port.results.size)
    }

    @Test
    fun `reports using server transaction id never local id`() = runTest {
        val port = RecordingPort()
        val reporter = ReportTransactionProgress(
            port,
            FakeDeviceStore(Device.create(deviceId.toString(), "slug", "Phone")),
        )
        val local = Transaction.create(
            namespace = clusterId.toString(),
            type = TransactionType.TILL,
            remoteTransactionId = remoteId,
            commandId = "dddddddd-dddd-4ddd-8ddd-dddddddddddd",
        )

        reporter.reportStatus(local.copy(status = TransactionStatus.PROCESSING))

        assertEquals(1, port.results.size)
        val call = port.results.single()
        assertEquals(remoteId, call.remoteTransactionId)
        assertEquals("running", call.status)
        assertEquals("dddddddd-dddd-4ddd-8ddd-dddddddddddd", call.commandId)
        assertEquals(deviceId, call.deviceId)
        assertEquals(clusterId, call.clusterId)
        assertEquals(clusterId.toString(), call.clusterHeader)
    }

    @Test
    fun `does not retry after stale lease 409`() = runTest {
        val port = object : TransactionProgressPort {
            var calls = 0
            override suspend fun reportResult(
                remoteTransactionId: UUID,
                status: String,
                message: String?,
                kind: String?,
                commandId: String?,
                deviceId: UUID?,
                clusterId: UUID?,
                clusterHeader: String?,
            ) {
                calls++
                throw StaleAssignmentException(remoteTransactionId, commandId)
            }

            override suspend fun reportUssdScreen(
                remoteTransactionId: UUID,
                message: String,
                commandId: String?,
                deviceId: UUID?,
                clusterId: UUID?,
                clusterHeader: String?,
            ) = Unit
        }
        val reporter = ReportTransactionProgress(port, FakeDeviceStore(null))
        val txn = Transaction.create(
            namespace = "ns",
            remoteTransactionId = remoteId,
            commandId = "cmd-1",
        )

        reporter.reportStatus(txn.copy(status = TransactionStatus.SUCCESS, responseMessage = "done"))
        reporter.reportStatus(txn.copy(status = TransactionStatus.SUCCESS, responseMessage = "done"))

        assertEquals(2, port.calls) // each status change attempts once; no internal retry loop
    }

    private class FakeDeviceStore(private var device: Device?) : DeviceLocalStorePort {
        override fun get(): Device? = device
        override fun save(device: Device) {
            this.device = device
        }

        override fun clear() {
            device = null
        }
    }

    private class RecordingPort : TransactionProgressPort {
        data class ResultCall(
            val remoteTransactionId: UUID,
            val status: String,
            val commandId: String?,
            val deviceId: UUID?,
            val clusterId: UUID?,
            val clusterHeader: String?,
        )

        val results = mutableListOf<ResultCall>()

        override suspend fun reportResult(
            remoteTransactionId: UUID,
            status: String,
            message: String?,
            kind: String?,
            commandId: String?,
            deviceId: UUID?,
            clusterId: UUID?,
            clusterHeader: String?,
        ) {
            results += ResultCall(
                remoteTransactionId,
                status,
                commandId,
                deviceId,
                clusterId,
                clusterHeader,
            )
        }

        override suspend fun reportUssdScreen(
            remoteTransactionId: UUID,
            message: String,
            commandId: String?,
            deviceId: UUID?,
            clusterId: UUID?,
            clusterHeader: String?,
        ) = Unit
    }
}
