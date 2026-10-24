package com.onebingwa.app.kubelet.infrastructure.adapter

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.devices.infrastructure.UserFacingErrors
import com.onebingwa.app.kubelet.application.ports.outbound.KubeletReportPort
import com.onebingwa.app.kubelet.domain.DeviceReport
import com.onebingwa.app.kubelet.domain.NodeReport
import com.onebingwa.app.kubelet.infrastructure.mappers.toRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HttpKubeletReportAdapter @Inject constructor(
    private val api: ApiService,
) : KubeletReportPort {

    override suspend fun reportDevice(report: DeviceReport) {
        val response = api.reportWorkerDeviceStatus(report.toRequest())
        if (!response.isSuccessful) {
            val message = UserFacingErrors.of(
                response.errorBody()?.toApiError()?.message,
                "Could not report device status",
            )
            throw Exception(message)
        }
    }

    override suspend fun reportNodes(reports: List<NodeReport>) {
        if (reports.isEmpty()) return
        val response = api.reportWorkerNodeStatus(reports.toRequest())
        if (!response.isSuccessful) {
            val message = UserFacingErrors.of(
                response.errorBody()?.toApiError()?.message,
                "Could not report node status",
            )
            throw Exception(message)
        }
    }

    override suspend fun renewPresenceLease() {
        val response = api.renewWorkerLease()
        if (!response.isSuccessful) {
            val message = UserFacingErrors.of(
                response.errorBody()?.toApiError()?.message,
                "Could not renew device online status",
            )
            throw Exception(message)
        }
    }
}
