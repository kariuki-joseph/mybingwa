package com.onebingwa.app.worker.infrastructure.dto

import com.google.gson.Gson
import com.onebingwa.app.worker.domain.CONNECT_NAMESPACE
import com.onebingwa.app.worker.domain.MembershipKind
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
                displayName = "Cedar",
                credential = "dk_test",
            ),
        ).toDomain()

        assertEquals("group-from-backend", enrollment.namespace)
        assertEquals(MembershipKind.WORKER, enrollment.kind)
    }

    @Test
    fun `enroll dto maps group description`() {
        val enrollment = GroupEnrollmentDto(
            namespace = "group-1",
            clusterName = "Till 5-10-30",
            description = "Small amounts",
            device = GroupEnrollmentDeviceDto(
                id = "otter-7k",
                displayName = "Cedar",
                credential = "dk_test",
            ),
        ).toDomain()

        assertEquals("Small amounts", enrollment.description)
    }

    @Test
    fun `worker me maps groups with offers href and ignores leftover offer code`() {
        val href = "https://api.onebingwa.com/api/v1/worker/groups/group-a/offers"
        val profile = WorkerMeDto(
            slug = "otter-7k",
            displayName = "Cedar",
            groups = listOf(
                WorkerMeGroupDto(
                    id = "group-a",
                    name = "Till A",
                    description = "Front till",
                    capabilities = listOf("run_ussd"),
                    links = WorkerMeGroupLinksDto(offers = HalHrefDto(href)),
                ),
                WorkerMeGroupDto(
                    id = "group-b",
                    name = "Inbox",
                    description = "SMS replies",
                    capabilities = listOf("send_messages"),
                ),
            ),
        ).toWorkerProfile()

        assertEquals("otter-7k", profile.slug)
        assertEquals("Cedar", profile.displayName)
        assertEquals("group-a", profile.groups[0].namespace)
        assertEquals("Front till", profile.groups[0].description)
        assertEquals(listOf("run_ussd"), profile.groups[0].capabilities)
        assertEquals(href, profile.groups[0].offersHref)
        assertEquals("", profile.groups[1].offersHref)
        assertEquals("SMS replies", profile.groups[1].description)
    }

    @Test
    fun `worker me with empty groups has no leftover cluster fields`() {
        val profile = WorkerMeDto(
            slug = "otter-7k",
            displayName = "Cedar",
        ).toWorkerProfile()

        assertEquals("Cedar", profile.displayName)
        assertEquals(emptyList<com.onebingwa.app.worker.domain.GroupSummary>(), profile.groups)
    }

    @Test
    fun `gson parses snake_case groups from worker me`() {
        val json = """
            {
              "slug": "otter-7k",
              "display_name": "Cedar",
              "groups": [
                {
                  "id": "group-a",
                  "name": "Till A",
                  "description": "Front till",
                  "capabilities": ["run_ussd"],
                  "_links": {
                    "offers": { "href": "https://api.onebingwa.com/api/v1/worker/groups/group-a/offers" }
                  }
                },
                {
                  "id": "group-b",
                  "name": "Inbox",
                  "description": "SMS replies",
                  "capabilities": ["send_messages"]
                }
              ]
            }
        """.trimIndent()

        val profile = Gson().fromJson(json, WorkerMeDto::class.java).toWorkerProfile()

        assertEquals("Cedar", profile.displayName)
        assertEquals("Front till", profile.groups[0].description)
        assertEquals("SMS replies", profile.groups[1].description)
        assertEquals(
            "https://api.onebingwa.com/api/v1/worker/groups/group-a/offers",
            profile.groups[0].offersHref,
        )
        assertEquals("", profile.groups[1].offersHref)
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
                "id": "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",
                "slug": "cobra-n4",
                "display_name": "cobra-n4",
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
        assertEquals("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa", enrollment.deviceId)
        assertEquals("cobra-n4", enrollment.slug)
        assertEquals("cobra-n4", enrollment.deviceName)
        assertEquals("dk_test_abc", enrollment.credential)
        assertEquals(listOf("22222222-2222-4222-8222-222222222222"), dto.offerIds)
        assertEquals("SM-A266B", dto.device?.model)
    }

    @Test
    fun `connect enroll maps device identity businessName webhookUrl and credential`() {
        val json = """
            {
              "businessName": "Kito Traders",
              "webhookUrl": "https://api.example.com/api/v1/webhooks/connect",
              "credential": "dk_test_connect",
              "device": {
                "id": "11111111-1111-4111-8111-111111111111",
                "slug": "till-phone",
                "displayName": "till-phone",
                "model": "Pixel 8"
              }
            }
        """.trimIndent()

        val enrollment = Gson().fromJson(json, ConnectEnrollmentDto::class.java).toDomain()

        assertEquals(CONNECT_NAMESPACE, enrollment.namespace)
        assertEquals("Kito Traders", enrollment.clusterName)
        assertEquals("dk_test_connect", enrollment.credential)
        assertEquals("https://api.example.com/api/v1/webhooks/connect", enrollment.webhookUrl)
        assertEquals("11111111-1111-4111-8111-111111111111", enrollment.deviceId)
        assertEquals("till-phone", enrollment.slug)
        assertEquals("till-phone", enrollment.deviceName)
        assertEquals(MembershipKind.CONNECT, enrollment.kind)
        assertTrue(enrollment.isConnect())
    }

    @Test
    fun `connect preview prefers camelCase businessName`() {
        val dto = Gson().fromJson(
            """{"businessName":"Kito Traders"}""",
            EnrollmentPreviewDto::class.java,
        )

        assertEquals("Kito Traders", dto.displayName())
        assertEquals("Kito Traders", dto.businessName)
    }

    @Test
    fun `gson maps group id onto worker me namespace`() {
        val fromGroups = Gson().fromJson(
            """{"slug":"otter-7k","display_name":"Cedar","groups":[{"id":"ns-new","name":"Till"}]}""",
            WorkerMeDto::class.java,
        )

        val profile = fromGroups.toWorkerProfile()
        assertEquals("ns-new", profile.groups.single().namespace)
        assertEquals("Till", profile.groups.single().name)
    }

    @Test
    fun `gson parses worker group offers code separate from catalog id`() {
        val json = """
            {
              "offers": [
                {
                  "id": "11111111-1111-4111-8111-111111111111",
                  "ussd_code": "*544#",
                  "code": "sms_gitft_11",
                  "steps": []
                }
              ]
            }
        """.trimIndent()

        val dto = Gson().fromJson(json, ClusterOffers::class.java).offers.single()

        assertEquals("11111111-1111-4111-8111-111111111111", dto.id)
        assertEquals("sms_gitft_11", dto.code)
        assertEquals("*544#", dto.ussdCode)
    }
}
