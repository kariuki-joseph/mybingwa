package com.onebingwa.app.worker.infrastructure.dto

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupJoinDtosTest {

    @Test
    fun `enroll dto prefers groupId over clusterId`() {
        val enrollment = GroupEnrollmentDto(
            clusterId = "legacy-cluster",
            namespace = "group-from-backend",
            clusterName = "Till 5-10-30",
            deviceId = "otter-7k",
            deviceName = "Cedar",
            credential = "dk_test",
        ).toDomain()

        assertEquals("group-from-backend", enrollment.clusterId)
        assertEquals("group-from-backend", enrollment.groupId)
    }

    @Test
    fun `enroll dto falls back to clusterId when groupId is blank`() {
        val enrollment = GroupEnrollmentDto(
            clusterId = "legacy-cluster",
            namespace = "",
            clusterName = "Till 5-10-30",
            deviceId = "otter-7k",
            deviceName = "Cedar",
            credential = "dk_test",
        ).toDomain()

        assertEquals("legacy-cluster", enrollment.groupId)
    }

    @Test
    fun `enroll dto maps group description`() {
        val enrollment = GroupEnrollmentDto(
            clusterId = "group-1",
            namespace = "group-1",
            clusterName = "Till 5-10-30",
            description = "Small amounts",
            deviceId = "otter-7k",
            deviceName = "Cedar",
            credential = "dk_test",
        ).toDomain()

        assertEquals("Small amounts", enrollment.description)
    }

    @Test
    fun `worker profile prefers matching groups entry for name and description`() {
        val profile = WorkerProfileDto(
            clusterId = "group-a",
            namespace = "group-a",
            clusterName = "Till A",
            description = "Scoped description",
            groups = listOf(
                WorkerGroupSummaryDto(
                    namespace = "group-a",
                    name = "Till A",
                    description = "Front till",
                ),
                WorkerGroupSummaryDto(
                    namespace = "group-b",
                    name = "Inbox",
                    description = "SMS replies",
                ),
            ),
        ).toWorkerProfile("group-a")

        assertEquals("group-a", profile.groupId)
        assertEquals("Till A", profile.groupName)
        assertEquals("Front till", profile.description)
        assertEquals("SMS replies", profile.groups[1].description)
    }

    @Test
    fun `worker profile falls back to top-level description when groups is empty`() {
        val profile = WorkerProfileDto(
            clusterId = "group-a",
            namespace = "group-a",
            clusterName = "Till A",
            description = "Front till",
        ).toWorkerProfile("group-a")

        assertEquals("Front till", profile.description)
        assertEquals(emptyList<WorkerGroupSummaryDto>(), profile.groups)
    }

    @Test
    fun `gson parses snake_case groups description from worker me`() {
        val json = """
            {
              "group_id": "group-a",
              "cluster_name": "Till A",
              "description": "Scoped",
              "groups": [
                {"group_id": "group-a", "name": "Till A", "description": "Front till"},
                {"group_id": "group-b", "name": "Inbox", "description": "SMS replies"}
              ]
            }
        """.trimIndent()

        val profile = Gson().fromJson(json, WorkerProfileDto::class.java).toWorkerProfile("group-a")

        assertEquals("Front till", profile.description)
        assertEquals("SMS replies", profile.groups[1].description)
    }

    @Test
    fun `enroll dto ignores routing metadata from the api`() {
        val json = """
            {
              "cluster_id": "group-1",
              "group_id": "group-1",
              "cluster_name": "Till 5-10",
              "device_id": "bison-j3",
              "device_name": "Cedar",
              "credential": "dk_test",
              "routing_amounts": [6, 5],
              "offer_sell_prices": [
                {"group_id": "group-1", "offer_id": "11111111-1111-4111-8111-111111111111", "sell_amounts": [6, 5]}
              ]
            }
        """.trimIndent()

        val enrollment = Gson().fromJson(json, GroupEnrollmentDto::class.java).toDomain()

        assertEquals("group-1", enrollment.groupId)
        assertEquals("Till 5-10", enrollment.clusterName)
        assertEquals("dk_test", enrollment.credential)
    }

    @Test
    fun `worker profile ignores routing metadata from worker me`() {
        val json = """
            {
              "group_id": "group-a",
              "cluster_name": "Till A",
              "routing_amounts": [6, 5],
              "offer_sell_prices": [
                {"group_id": "group-a", "offer_id": "11111111-1111-4111-8111-111111111111", "sell_amounts": [6, 5]}
              ]
            }
        """.trimIndent()

        val profile = Gson().fromJson(json, WorkerProfileDto::class.java).toWorkerProfile("group-a")

        assertEquals("group-a", profile.groupId)
        assertEquals("Till A", profile.groupName)
        assertTrue(profile.groups.isEmpty())
    }

    @Test
    fun `gson maps namespace or group_id onto dto namespace`() {
        val fromLegacy = Gson().fromJson(
            """{"group_id":"ns-legacy","cluster_name":"Till"}""",
            WorkerProfileDto::class.java,
        )
        val fromNamespace = Gson().fromJson(
            """{"namespace":"ns-new","cluster_name":"Till"}""",
            WorkerProfileDto::class.java,
        )

        assertEquals("ns-legacy", fromLegacy.namespace)
        assertEquals("ns-new", fromNamespace.namespace)
    }
}
