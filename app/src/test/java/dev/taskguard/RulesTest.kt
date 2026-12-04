package dev.taskguard

import org.junit.Assert.*
import org.junit.Test

class RulesTest {
    @Test fun empty() { assertNotNull(invalid("", "")) }
    @Test fun whitespace() { assertNotNull(invalid(" \t ", "")) }
    @Test fun oneCharacter() { assertNull(invalid("A", "")) }
    @Test fun maximum() { assertNull(invalid("A".repeat(100), "")) }
    @Test fun tooLong() { assertNotNull(invalid("A".repeat(101), "")) }
    @Test fun descriptionBoundary() { assertNull(invalid("A", "B".repeat(500))) }
    @Test fun descriptionOverflow() { assertNotNull(invalid("A", "B".repeat(501))) }
    @Test fun trimBeforeLength() { assertNull(invalid(" " + "A".repeat(100) + " ", "")) }
    @Test fun completedFilter() { assertEquals(listOf(done), tasks.visible(Filter.Completed, "")) }
    @Test fun pendingFilter() { assertEquals(listOf(todo), tasks.visible(Filter.Pending, "")) }
    @Test fun titleSearch() { assertEquals(listOf(todo), tasks.visible(Filter.All, " MILK ")) }
    @Test fun combinedFilter() { assertTrue(tasks.visible(Filter.Completed, "milk").isEmpty()) }
    @Test fun statistics() { assertEquals(1, tasks.completedCount()) }
    private val todo = Task(title = "Buy milk")
    private val done = Task(title = "Walk", completed = true)
    private val tasks = listOf(todo, done)
}
