package dev.taskguard

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET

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

@Dao interface TaskDao {
    @Query("SELECT * FROM Task ORDER BY id DESC") fun observe(): Flow<List<Task>>
    @Query("SELECT * FROM Task WHERE completed = :done ORDER BY id DESC") suspend fun byStatus(done: Boolean): List<Task>
    @Insert suspend fun insert(task: Task): Long
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun importRows(tasks: List<Task>): List<Long>
    @Update suspend fun update(task: Task): Int
    @Delete suspend fun delete(task: Task): Int
}
@Database(entities = [Task::class], version = 1, exportSchema = false)
abstract class TaskDb : RoomDatabase() { abstract fun tasks(): TaskDao }

data class RemoteTask(val id: Long, val title: String, val completed: Boolean)
interface TodoApi { @GET("todos") suspend fun todos(): List<RemoteTask> }
fun api(url: String = "https://jsonplaceholder.typicode.com/", client: OkHttpClient = OkHttpClient()): TodoApi =
    Retrofit.Builder().baseUrl(url).client(client).addConverterFactory(MoshiConverterFactory.create(
        Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build())).build().create(TodoApi::class.java)

interface Repository {
    val tasks: Flow<List<Task>>
    suspend fun save(task: Task)
    suspend fun delete(task: Task)
    suspend fun import(): Int
}
class LocalRepository(private val dao: TaskDao, private val api: TodoApi) : Repository {
    override val tasks get() = dao.observe()
    override suspend fun save(task: Task) {
        if (task.id == 0L) dao.insert(task) else check(dao.update(task) == 1)
    }
    override suspend fun delete(task: Task) { check(dao.delete(task) == 1) }
    override suspend fun import(): Int {
        val rows = api.todos().map {
            require(it.id > 0 && it.title.isNotBlank())
            Task(title = it.title.trim().take(100), completed = it.completed, remoteId = it.id)
        }
        return dao.importRows(rows).count { it != -1L }
    }
}
