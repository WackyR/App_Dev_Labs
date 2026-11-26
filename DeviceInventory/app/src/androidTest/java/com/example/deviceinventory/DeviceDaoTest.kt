package com.example.deviceinventory

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DeviceDaoTest {
    private lateinit var db: InventoryDatabase
    private lateinit var dao: DeviceDao

    @Before fun openDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, InventoryDatabase::class.java
        ).build()
        dao = db.deviceDao()
    }

    @After fun closeDatabase() { db.close() }

    @Test fun createReadUpdateDelete() = runBlocking {
        assertTrue(dao.getAll().isEmpty())
        val id = dao.insert(DeviceEntity(name = "Sensor-A", battery = 80))
        assertTrue(id > 0)
        val original = dao.getAll().single()
        assertEquals(id, original.id)
        assertEquals("Sensor-A", original.name)
        assertEquals(80, original.battery)
        val changed = original.copy(name = "Sensor-Z", battery = 65)
        assertEquals(1, dao.update(changed))
        assertEquals(changed, dao.getAll().single())
        assertEquals(1, dao.delete(changed))
        assertTrue(dao.getAll().isEmpty())
    }

    @Test fun duplicateNamesAndIndependentUpdate() = runBlocking {
        val id1 = dao.insert(DeviceEntity(name = "Sensor", battery = 50))
        val id2 = dao.insert(DeviceEntity(name = "Sensor", battery = 60))
        assertNotEquals(id1, id2)
        assertEquals(2, dao.getAll().size)
        val row1 = dao.getAll().first { it.id == id1 }
        dao.delete(row1)
        val remaining = dao.getAll().single()
        assertEquals(id2, remaining.id)
    }

    @Test fun missingIdUpdateAndDeleteReturnZero() = runBlocking {
        val fakeRow = DeviceEntity(id = 999, name = "Ghost", battery = 10)
        assertEquals(0, dao.update(fakeRow))
        assertEquals(0, dao.delete(fakeRow))
        assertTrue(dao.getAll().isEmpty())
    }

    @Test fun observableReadsFlow() = runBlocking {
        val flow = dao.observeAll()
        val initialList = flow.first()
        assertTrue(initialList.isEmpty())

        dao.insert(DeviceEntity(name = "Gateway", battery = 90))
        val updatedList = flow.first { it.isNotEmpty() }
        assertEquals(1, updatedList.size)
        assertEquals("Gateway", updatedList[0].name)
    }
}
