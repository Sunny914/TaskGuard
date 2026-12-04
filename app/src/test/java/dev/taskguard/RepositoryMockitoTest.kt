package dev.taskguard

import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.*
import org.mockito.kotlin.*

class RepositoryMockitoTest {
    private val dao = mock<TaskDao>()
    private val service = mock<TodoApi>()
    private val repo = LocalRepository(dao, service)
    @Test fun importCountsInsertedRowsOnly() = runTest {
        whenever(service.todos()).thenReturn(listOf(RemoteTask(1, "One", false)))
        val rows = listOf(Task(title = "One", remoteId = 1))
        whenever(dao.importRows(rows)).thenReturn(listOf(5L), listOf(-1L))
        assertEquals(1, repo.import())
        assertEquals(0, repo.import())
        verify(dao, times(2)).importRows(rows)
    }
    @Test fun transportFailureDoesNotWrite() = runTest {
        whenever(service.todos()).thenThrow(IllegalStateException("offline"))
        assertTrue(runCatching { repo.import() }.exceptionOrNull() is IllegalStateException)
        verifyNoInteractions(dao)
    }
}
