package com.onebingwa.app.worker.infrastructure.dto

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupJoinDtosTest {

    @Test
    fun `enroll dto maps namespace`() {
        val enrollment = GroupEnrollmentDto(
            namespace = "group-from-backend",
            clusterName = "Till 5-10-30",
            device = GroupEnrollmentDeviceDto(
                id = "otter-7k",
                name = "Cedar",
                credential = "dk_test",
            ),
        ).toDomain()

        assertEquals("group-from-backend", enrollment.namespace)
    }

    @Test
    fun `enroll dto maps group description`() {
        val enrollment = GroupEnrollmentDto(
            namespace = "group-1",
            clusterName = "Till 5-10-30",
            description = "Small amounts",
            device = GroupEnrollmentDeviceDto(
                id = "otter-7k",
                name = "Cedar",
                credential = "dk_test",
            ),
        ).toDomain()

        assertEquals("Small amounts", enrollment.description)
    }

    @Test
    fun `worker profile prefers matching groups entry for name and description`() {
        val profile = WorkerProfileDto(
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

        assertEquals("group-a", profile.namespace)
        assertEquals("Till A", profile.groupName)
        assertEquals("Front till", profile.description)
        assertEquals("SMS replies", profile.groups[1].description)
    }

    @Test
    fun `worker profile falls back to top-level description when groups is empty`() {
        val profile = WorkerProfileDto(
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
              "namespace": "group-a",
              "cluster_name": "Till A",
              "description": "Scoped",
              "groups": [
                {"namespace": "group-a", "name": "Till A", "description": "Front till"},
                {"namespace": "group-b", "name": "Inbox", "description": "SMS replies"}
              ]
            }
        """.trimIndent()

        val profile = Gson().fromJson(json, WorkerProfileDto::class.java).toWorkerProfile("group-a")

        assertEquals("Front till", profile.description)
        assertEquals("SMS replies", profile.groups[1].description)
    }

    @Test
    fun `gson parses nested device on public enrollment response`() {
        val json = """
            {
              "namespace": "11111111-1111-4111-8111-111111111111",
              "cluster_name": "Joel G",
              "description": "Worker till",
              "capabilities": ["send_messages", "run_ussd"],
              "offer_ids": ["22222222-2222-4222-8222-222222222222"],
              "device": {
                "id": "cobra-n4",
                "name": "cobra-n4",
                "model": "SM-A266B",
                "credential": "dk_test_abc"
              }
            }
        """.trimIndent()

        val dto = Gson().fromJson(json, GroupEnrollmentDto::class.java)
        val enrollment = dto.toDomain()

        assertEquals("11111111-1111-4111-8111-111111111111", enrollment.namespace)
        assertEquals("Joel G", enrollment.clusterName)
        assertEquals("Worker till", enrollment.description)
        assertEquals("cobra-n4", enrollment.deviceId)
        assertEquals("cobra-n4", enrollment.deviceName)
        assertEquals("dk_test_abc", enrollment.credential)
        assertEquals(listOf("22222222-2222-4222-8222-222222222222"), dto.offerIds)
        assertEquals("SM-A266B", dto.device?.model)
    }

    @Test
    fun `enroll dto ignores routing metadata from the api`() {
        val json = """
            {
              "namespace": "group-1",
              "cluster_name": "Till 5-10",
              "device": {
                "id": "bison-j3",
                "name": "Cedar",
                "credential": "dk_test"
              },
              "routing_amounts": [6, 5],
              "offer_sell_prices": [
                {"namespace": "group-1", "offer_id": "11111111-1111-4111-8111-111111111111", "sell_amounts": [6, 5]}
              ]
            }
        """.trimIndent()

        val enrollment = Gson().fromJson(json, GroupEnrollmentDto::class.java).toDomain()

        assertEquals("group-1", enrollment.namespace)
        assertEquals("Till 5-10", enrollment.clusterName)
        assertEquals("dk_test", enrollment.credential)
    }

    @Test
    fun `worker profile ignores routing metadata from worker me`() {
        val json = """
            {
              "namespace": "group-a",
              "cluster_name": "Till A",
              "routing_amounts": [6, 5],
              "offer_sell_prices": [
                {"namespace": "group-a", "offer_id": "11111111-1111-4111-8111-111111111111", "sell_amounts": [6, 5]}
              ]
            }
        """.trimIndent()

        val profile = Gson().fromJson(json, WorkerProfileDto::class.java).toWorkerProfile("group-a")

        assertEquals("group-a", profile.namespace)
        assertEquals("Till A", profile.groupName)
        assertTrue(profile.groups.isEmpty())
    }

    @Test
    fun `gson maps namespace onto dto namespace`() {
        val fromNamespace = Gson().fromJson(
            """{"namespace":"ns-new","cluster_name":"Till"}""",
            WorkerProfileDto::class.java,
        )

        assertEquals("ns-new", fromNamespace.namespace)
    }
}
