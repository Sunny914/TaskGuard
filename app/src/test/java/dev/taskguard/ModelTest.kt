package dev.taskguard

import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class ModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repo = mockk<Repository>(relaxed = true)
    private val events = mockk<AnalyticsTracker>(relaxed = true)
    private lateinit var model: TaskModel
    @Before fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { repo.tasks } returns flowOf(emptyList())
        model = TaskModel(repo, events)
    }
    @After fun tearDown() { Dispatchers.resetMain() }
    @Test fun doubleSaveWritesOnceAndExcludesTextFromEvent() {
        model.edit()
        repeat(2) { model.save(" Check ", " notes ", Priority.High) }
        assertTrue(model.ui.value.busy)
        dispatcher.scheduler.advanceUntilIdle()
        coVerify(exactly = 1) { repo.save(Task(title = "Check", description = "notes", priority = Priority.High)) }
        verify(exactly = 1) { events.track("task_created", mapOf("priority" to "High", "status" to "success")) }
        assertNull(model.ui.value.editor)
    }
    @Test fun failedSaveKeepsDraft() {
        coEvery { repo.save(any()) } throws IllegalStateException()
        model.edit()
        model.save("Check", "", Priority.Low)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("Storage error", model.ui.value.message)
        assertNotNull(model.ui.value.editor)
        verify(exactly = 0) { events.track("task_created", any()) }
    }
    @Test fun togglePersistsAndTracksCompletion() {
        val row = Task(7, "Check")
        model.toggle(row)
        dispatcher.scheduler.advanceUntilIdle()
        coVerify { repo.save(row.copy(completed = true)) }
        verify { events.track("task_completed", mapOf("priority" to "Medium", "status" to "success")) }
    }
}
