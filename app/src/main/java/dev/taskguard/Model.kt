package dev.taskguard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.io.IOException

fun interface AnalyticsTracker { fun track(name: String, props: Map<String, Any>) }
val silent = AnalyticsTracker { _, _ -> }
data class Dashboard(val rows: List<Task>? = null, val filter: Filter = Filter.All,
    val search: String = "", val editor: Task? = null, val deletion: Task? = null,
    val busy: Boolean = false, val message: String = "", val retry: Boolean = false,
    val storageError: Boolean = false)

class TaskModel(private val repo: Repository, private val analytics: AnalyticsTracker) : ViewModel() {
    private val state = MutableStateFlow(Dashboard())
    val ui = state.asStateFlow()
    private var observation: Job? = null
    init { retryStorage() }
    fun retryStorage() {
        observation?.cancel()
        observation = viewModelScope.launch {
            try {
                repo.tasks.collect { rows ->
                    state.update { it.copy(rows = rows, storageError = false) }
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                state.update { it.copy(storageError = true) }
            }
        }
    }
    fun event(name: String, vararg pairs: Pair<String, Any>) {
        try { analytics.track(name, mapOf(*pairs)) }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { /* Analytics delivery must not fail a business operation. */ }
    }
    fun search(value: String) { state.update { it.copy(search = value) } }
    fun filter(value: Filter) {
        if (ui.value.filter == value) return
        state.update { it.copy(filter = value) }
        event("task_filter_changed", "filter" to value.name)
    }
    fun edit(task: Task = Task(title = "")) {
        if (task.id == 0L) event("create_task_clicked")
        state.update { it.copy(editor = task, message = "") }
    }
    fun confirm(task: Task?) { state.update { it.copy(deletion = task) } }
    fun cancel() { if (!ui.value.busy) state.update { it.copy(editor = null, deletion = null, message = "") } }
    fun save(title: String, description: String, priority: Priority) {
        val original = ui.value.editor ?: return
        if (ui.value.busy) return
        val problem = invalid(title, description)
        if (problem != null) {
            event("validation_failed", "reason" to problem)
            state.update { it.copy(message = problem) }
            return
        }
        action {
            repo.save(original.copy(title = title.trim(), description = description.trim(), priority = priority))
            success(if (original.id == 0L) "task_created" else "task_updated", priority)
            state.update { it.copy(editor = null) }
            "Task saved"
        }
    }
    fun toggle(task: Task) = action {
        repo.save(task.copy(completed = !task.completed))
        success(if (task.completed) "task_reopened" else "task_completed", task.priority)
        "Status updated"
    }
    fun remove() {
        val task = ui.value.deletion ?: return
        action {
            repo.delete(task)
            success("task_deleted", task.priority)
            confirm(null)
            "Task deleted"
        }
    }
    fun load() = action(true) {
        val count = repo.import()
        event("tasks_imported", "count" to count, "status" to "success")
        if (count == 0) "No new tasks" else "Imported $count tasks"
    }
    private fun success(name: String, priority: Priority) =
        event(name, "priority" to priority.name, "status" to "success")
    private fun action(importing: Boolean = false, work: suspend () -> String) {
        if (ui.value.busy) return
        state.update { it.copy(busy = true, message = "", retry = false) }
        viewModelScope.launch {
            try {
                val message = work()
                state.update { it.copy(message = message) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                val category = when (e) {
                    is HttpException -> "HTTP ${e.code()}"
                    is SocketTimeoutException -> "Timeout"
                    is com.squareup.moshi.JsonDataException, is com.squareup.moshi.JsonEncodingException,
                    is IllegalArgumentException, is java.io.EOFException -> "Invalid response"
                    is IOException -> "Network error"
                    else -> "Storage error"
                }
                if (importing) event("api_error", "category" to category)
                state.update { it.copy(message = category, retry = importing) }
            } finally { state.update { it.copy(busy = false) } }
        }
    }
}
