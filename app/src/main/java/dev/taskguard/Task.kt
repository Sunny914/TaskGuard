package dev.taskguard

import androidx.room.*

enum class Priority { Low, Medium, High }
enum class Filter { All, Pending, Completed }
@Entity(indices = [Index(value = ["remoteId"], unique = true)])
data class Task(@PrimaryKey(autoGenerate = true) val id: Long = 0, val title: String,
    val description: String = "", val priority: Priority = Priority.Medium,
    val completed: Boolean = false, val remoteId: Long? = null)

fun invalid(title: String, description: String): String? = when {
    title.isBlank() -> "Title required"
    title.trim().length > 100 -> "Title exceeds 100 characters"
    description.trim().length > 500 -> "Description exceeds 500 characters"
    else -> null
}
fun List<Task>.visible(filter: Filter, search: String) = filter { task ->
    (filter == Filter.All || task.completed == (filter == Filter.Completed)) &&
        task.title.contains(search.trim(), ignoreCase = true)
}
fun List<Task>.completedCount() = count { it.completed }

