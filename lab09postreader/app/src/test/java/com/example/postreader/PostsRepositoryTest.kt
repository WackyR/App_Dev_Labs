package com.example.postreader

import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.*
import org.junit.Assert.*

class PostsRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var client: OkHttpClient
    private lateinit var repository: PostsRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        client = OkHttpClient.Builder()
            .callTimeout(5, TimeUnit.SECONDS).build()
        repository = RemotePostsRepository(
            createPostsApi(server.url("/").toString(), client)
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
        client.dispatcher.executorService.shutdown()
        client.connectionPool.evictAll()
    }

    @Test
    fun success_mapsFieldsAndUsesGet() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody("""[{"userId":7,"id":21,
                "title":"Sensor inspection","body":"Check enclosure"}]"""))
        val result = repository.load()
        assertEquals(PostsResult.Success(listOf(
            Post(21, 7, "Sensor inspection", "Check enclosure")
        )), result)
        val request = server.takeRequest(1, TimeUnit.SECONDS)
        assertNotNull(request)
        assertEquals("GET", request!!.method)
        assertEquals("/posts", request.path)
    }

    @Test
    fun serverError_keepsStatusCode() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(503))
        assertEquals(PostsResult.Failure(FailureKind.HTTP, 503),
            repository.load())
    }

    @Test
    fun emptyArray_isSuccessfulContent() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("[]"))
        assertEquals(PostsResult.Success(emptyList<Post>()), repository.load())
    }

    @Test
    fun missingRequiredField_isDataFailure() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200)
            .setBody("""[{"userId":7,"id":21,"body":"No title"}]"""))
        assertEquals(PostsResult.Failure(FailureKind.DATA), repository.load())
    }
}
