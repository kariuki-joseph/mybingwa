package com.onebingwa.app.kubelet.domain

import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NodeReportDelta @Inject constructor() {
    private val lastPosted = AtomicReference<Map<String, NodeReport>>(emptyMap())

    fun changedSince(snapshots: List<NodeReport>): List<NodeReport> {
        val previous = lastPosted.get()
        val nextByCluster = snapshots.associateBy { it.clusterId }
        if (previous.keys != nextByCluster.keys) {
            return snapshots
        }
        return snapshots.filter { node ->
            node.isDelta(previous[node.clusterId])
        }
    }

    fun syncPosted(snapshots: List<NodeReport>) {
        lastPosted.set(snapshots.associateBy { it.clusterId })
    }

    fun reset() {
        lastPosted.set(emptyMap())
    }
}
