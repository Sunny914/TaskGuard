package dev.taskguard

import kotlinx.coroutines.runBlocking
import io.mockk.*
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.*
import org.junit.*
import org.junit.Assert.*
import retrofit2.HttpException
import java.util.concurrent.TimeUnit
import java.net.SocketTimeoutException

class ApiTest {
    private val server = MockWebServer()
    private lateinit var service: TodoApi
    @Before fun setUp() {
        server.start()
        service = api(server.url("/").toString(), OkHttpClient.Builder().readTimeout(1, TimeUnit.SECONDS).build())
    }
    @After fun tearDown() { server.shutdown() }
    @Test fun parsesRows() = runBlocking {
        server.enqueue(MockResponse().setBody("""[{"id":7,"title":"Review","completed":true}]"""))
        assertEquals(listOf(RemoteTask(7, "Review", true)), service.todos())
        assertEquals("/todos", server.takeRequest().path)
    }
    @Test fun repeatedResponseImportsOnlyNewIds() = runBlocking {
        val body = """[{"id":7,"title":"Review","completed":false}]"""
        repeat(2) { server.enqueue(MockResponse().setBody(body)) }
        val dao = mockk<TaskDao>()
        val expected = listOf(Task(title = "Review", remoteId = 7L))
        coEvery { dao.importRows(expected) } returnsMany listOf(listOf(1L), listOf(-1L))
        val repository = LocalRepository(dao, service)
        assertEquals(1, repository.import())
        assertEquals(0, repository.import())
        coVerify(exactly = 2) { dao.importRows(expected) }
    }
    @Test fun emptyArray() = runBlocking {
        server.enqueue(MockResponse().setBody("[]"))
        assertTrue(service.todos().isEmpty())
    }
    private fun httpError(code: Int) = runBlocking {
        server.enqueue(MockResponse().setResponseCode(code))
        assertEquals(code, (runCatching { service.todos() }.exceptionOrNull() as HttpException).code())
    }
    @Test fun missing() = httpError(404)
    @Test fun serverError() = httpError(500)
    @Test fun malformed() = runBlocking {
        server.enqueue(MockResponse().setBody("[{"))
        assertTrue(runCatching { service.todos() }.isFailure)
    }
    @Test fun timeout() = runBlocking {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))
        assertTrue(runCatching { service.todos() }.exceptionOrNull() is SocketTimeoutException)
    }
}
