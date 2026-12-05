package dev.taskguard

import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class RecoveryTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun cleanup() { Dispatchers.resetMain() }
    @Test fun observationFailurePreservesRowsAndRetryRecovers() {
        val repo = mockk<Repository>()
        val old = listOf(Task(1, "Old"))
        val fresh = listOf(Task(2, "Fresh"))
        var attempts = 0
        every { repo.tasks } returns flow {
            if (attempts++ == 0) {
                emit(old)
                throw IllegalStateException("database unavailable")
            }
            emit(fresh)
        }
        val model = TaskModel(repo, silent)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(old, model.ui.value.rows)
        assertTrue(model.ui.value.storageError)
        model.retryStorage()
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(fresh, model.ui.value.rows)
        assertFalse(model.ui.value.storageError)
    }
    @Test fun analyticsFailureDoesNotFailCreation() {
        val repo = mockk<Repository>(relaxed = true)
        every { repo.tasks } returns flow { emit(emptyList()) }
        val model = TaskModel(repo, AnalyticsTracker { _, _ -> throw IllegalStateException("tracker") })
        model.edit()
        model.save("Task", "", Priority.Low)
        dispatcher.scheduler.advanceUntilIdle()
        coVerify(exactly = 1) { repo.save(Task(title = "Task", priority = Priority.Low)) }
        assertEquals("Task saved", model.ui.value.message)
        assertNull(model.ui.value.editor)
        assertFalse(model.ui.value.busy)
    }
}
