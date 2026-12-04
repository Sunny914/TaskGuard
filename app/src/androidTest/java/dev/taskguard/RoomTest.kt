package dev.taskguard

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*

class RoomTest {
    private lateinit var db: TaskDb
    private lateinit var dao: TaskDao
    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), TaskDb::class.java).build()
        dao = db.tasks()
    }
    @After fun tearDown() { db.close() }
    @Test fun crudAndStatusQueries() = runBlocking {
        val row = Task(title = "Review")
        val saved = row.copy(id = dao.insert(row))
        assertEquals(listOf(saved), dao.observe().first())
        assertEquals(listOf(saved), dao.byStatus(false))
        val done = saved.copy(completed = true)
        assertEquals(1, dao.update(done))
        assertEquals(listOf(done), dao.byStatus(true))
        assertTrue(dao.byStatus(false).isEmpty())
        assertEquals(1, dao.delete(done))
        assertTrue(dao.observe().first().isEmpty())
    }
    @Test fun repeatedRemoteIdIsIgnored() = runBlocking {
        val rows = listOf(Task(title = "Imported", remoteId = 5))
        dao.importRows(rows)
        assertEquals(listOf(-1L), dao.importRows(rows))
        assertEquals(1, dao.observe().first().size)
    }
}
