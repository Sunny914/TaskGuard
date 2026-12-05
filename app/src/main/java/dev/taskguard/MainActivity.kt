package dev.taskguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    private val model by viewModels<TaskModel> { viewModelFactory {
        initializer {
            val app = application as TaskGuardApp
            TaskModel(app.repository, app.analytics)
        }
    } }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) model.event("app_opened")
        setContent { DashboardScreen(model) }
    }
}
@Composable fun DashboardScreen(model: TaskModel) {
    val ui by model.ui.collectAsState()
    val rows = ui.rows.orEmpty()
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xff245ac2),
        onSurface = Color(0xff142744), surface = Color(0xfff8faff))) {
        Surface(Modifier.fillMaxSize()) {
            LazyColumn(Modifier.padding(horizontal = 20.dp), contentPadding = PaddingValues(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text("TaskGuard", style = MaterialTheme.typography.headlineLarge)
                    Text("${rows.completedCount()} of ${rows.size} completed")
                    LinearProgressIndicator(progress = { if (rows.isEmpty()) 0f else rows.completedCount().toFloat()/rows.size },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
                    Row {
                        Button({ model.edit() }, enabled = !ui.busy) { Text("Create task") }
                        TextButton(model::load, enabled = !ui.busy) { Text(if (ui.retry) "Retry import" else "Import samples") }
                    }
                    OutlinedTextField(ui.search, model::search, Modifier.fillMaxWidth().testTag("search"),
                        singleLine = true, label = { Text("Search titles") })
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Filter.values().forEach { FilterChip(ui.filter == it, { model.filter(it) }, { Text(it.name) }) }
                    }
                    if ((ui.rows == null && !ui.storageError) || ui.busy) LinearProgressIndicator()
                    if (ui.storageError) {
                        Text("Unable to load tasks. Previously loaded tasks may be out of date.")
                        TextButton(model::retryStorage) { Text("Retry loading tasks") }
                    }
                    if (ui.message.isNotBlank()) Text(ui.message)
                    if (ui.rows != null && rows.visible(ui.filter, ui.search).isEmpty())
                        Text(if (rows.isEmpty()) "Your task list is empty" else "No matching tasks")
                }
                items(rows.visible(ui.filter, ui.search), key = { it.id }) { task ->
                    Card(Modifier.fillMaxWidth().testTag("task-${task.id}")) {
                        Column(Modifier.padding(12.dp)) {
                            Text(task.title, style = MaterialTheme.typography.titleMedium)
                            if (task.description.isNotEmpty()) Text(task.description)
                            Text("${task.priority} priority")
                            Row {
                                Checkbox(task.completed, { model.toggle(task) }, enabled = !ui.busy,
                                    modifier = Modifier.semantics { contentDescription = "Completion for ${task.title}" })
                                TextButton({ model.edit(task) }, enabled = !ui.busy) { Text("Edit") }
                                TextButton({ model.confirm(task) }, enabled = !ui.busy) { Text("Delete") }
                            }
                        }
                    }
                }
            }
        }
        ui.editor?.let { task ->
            var title by rememberSaveable(task.id) { mutableStateOf(task.title) }
            var desc by rememberSaveable(task.id) { mutableStateOf(task.description) }
            var priority by rememberSaveable(task.id) { mutableStateOf(task.priority) }
            AlertDialog(onDismissRequest = model::cancel,
                title = { Text(if (task.id == 0L) "New task" else "Edit task") },
                text = { Column(Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(title, { title = it }, Modifier.testTag("title"), label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(desc, { desc = it }, Modifier.testTag("description"), label = { Text("Description") })
                    Row { Priority.values().forEach { FilterChip(priority == it, { priority = it }, { Text(it.name) }) } }
                    if (ui.message.isNotEmpty()) Text(ui.message)
                } }, confirmButton = { Button({ model.save(title, desc, priority) }, enabled = !ui.busy) { Text("Save") } },
                dismissButton = { TextButton(model::cancel) { Text("Cancel") } })
        }
        ui.deletion?.let {
            AlertDialog(onDismissRequest = model::cancel, title = { Text("Delete task?") }, text = { Text(it.title) },
                confirmButton = { TextButton(model::remove, enabled = !ui.busy) { Text("Confirm deletion") } },
                dismissButton = { TextButton(model::cancel) { Text("Cancel") } })
        }
    }
}
