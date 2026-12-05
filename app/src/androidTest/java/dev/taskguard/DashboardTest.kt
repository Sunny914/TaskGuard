package dev.taskguard

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class DashboardTest {
    @get:Rule val ui = androidx.compose.ui.test.junit4.createComposeRule()
    private lateinit var db: TaskDb
    private val models = androidx.lifecycle.ViewModelStore()
    @org.junit.Before fun setUp() {
        db = androidx.room.Room.inMemoryDatabaseBuilder(
            androidx.test.core.app.ApplicationProvider.getApplicationContext(), TaskDb::class.java
        ).build()
        val model = TaskModel(LocalRepository(db.tasks(), api()), silent)
        models.put("dashboard", model)
        ui.setContent { DashboardScreen(model) }
    }
    @org.junit.After fun tearDown() {
        ui.runOnUiThread { models.clear() }
        db.close()
    }
    @Test fun validateCreateEditCompleteFilterDelete() {
        val title = "Review " + System.nanoTime()
        fun click(label: String) = ui.onNodeWithText(label).performClick()
        ui.onNodeWithText("TaskGuard").assertIsDisplayed()
        click("Create task")
        click("Save")
        ui.onAllNodesWithText("Title required").onLast().assertExists()
        ui.onNodeWithTag("title").performTextInput(title)
        click("Save")
        ui.onNodeWithTag("search").performTextInput(title)
        ui.waitUntil(5000) { ui.onAllNodesWithText("Edit").fetchSemanticsNodes().isNotEmpty() }
        click("Edit")
        ui.onNodeWithTag("description").performTextInput("Reviewed")
        click("Save")
        ui.waitUntil(5000) { ui.onAllNodesWithText("Reviewed").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("Completion for $title").performClick()
        ui.waitUntil(5000) { ui.onAllNodes(isToggleable() and isOn()).fetchSemanticsNodes().isNotEmpty() }
        click("Pending")
        ui.onNodeWithText("Reviewed").assertDoesNotExist()
        click("Completed")
        click("Delete")
        click("Cancel")
        click("Delete")
        click("Confirm deletion")
        ui.waitUntil(5000) { ui.onAllNodesWithText("Reviewed").fetchSemanticsNodes().isEmpty() }
    }
}
