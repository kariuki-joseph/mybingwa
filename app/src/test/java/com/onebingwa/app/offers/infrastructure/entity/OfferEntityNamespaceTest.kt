package com.onebingwa.app.offers.infrastructure.entity

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.onebingwa.app.data.local.database.AppDatabase
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.infrastructure.dao.OfferDao
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29], manifest = Config.NONE)
class OfferEntityNamespaceTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: OfferDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = db.offerDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `same catalog offer id can be stored for two namespaces`() = runBlocking {
        val catalogId = UUID.randomUUID()
        dao.insert(offer(catalogId, "ns-a"))
        dao.insert(offer(catalogId, "ns-b"))

        assertEquals(2, dao.getAllOffers().size)
        assertEquals("ns-a", dao.getOffer("ns-a", catalogId)?.namespace)
        assertEquals("ns-b", dao.getOffer("ns-b", catalogId)?.namespace)
    }

    @Test
    fun `deleting namespace A offers leaves namespace B intact`() = runBlocking {
        val catalogA = UUID.randomUUID()
        val catalogB = UUID.randomUUID()
        dao.insert(offer(catalogA, "ns-a"))
        dao.insert(offer(catalogB, "ns-b"))

        dao.deleteByNamespace("ns-a")

        assertEquals(1, dao.getAllOffers().size)
        assertEquals(null, dao.getOffer("ns-a", catalogA))
        assertEquals("ns-b", dao.getOffer("ns-b", catalogB)?.namespace)
        assertEquals(1, dao.getOffersByNamespace("ns-b").size)
        assertEquals(0, dao.getOffersByNamespace("ns-a").size)
    }

    @Test(expected = SQLiteConstraintException::class)
    fun `same namespace and catalog offer id still conflicts`() = runBlocking {
        val catalogId = UUID.randomUUID()
        dao.insert(offer(catalogId, "ns-a"))
        dao.insert(offer(catalogId, "ns-a"))
    }

    private fun offer(catalogId: UUID, namespace: String) = OfferEntity(
        id = catalogId,
        namespace = namespace,
        name = "250MB",
        ussdCode = "*544#",
        price = 20,
        type = OfferType.DATA,
    )
}
