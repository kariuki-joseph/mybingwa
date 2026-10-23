package com.onebingwa.app.worker.infrastructure.mapper

import com.onebingwa.app.transactions.domain.model.JobLease
import com.onebingwa.app.worker.infrastructure.dto.AssignedJobDto

fun AssignedJobDto.toJobLeaseOrNull(): JobLease? {
    val commandId = commandId.trim()
    if (commandId.isEmpty() || fencingToken <= 0) return null
    return JobLease.create(
        commandId = commandId,
        fencingToken = fencingToken,
        leaseTtlSeconds = leaseTtlSeconds.coerceAtLeast(1),
    )
}
