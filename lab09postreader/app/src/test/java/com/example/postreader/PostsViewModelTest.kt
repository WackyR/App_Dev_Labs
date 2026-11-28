package com.example.postreader

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class PostsViewModelTest {
    private val main = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(main)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun retry_movesErrorToContent() = runTest(main) {
        var calls = 0
        val posts = listOf(Post(1, 1, "Inspection", "Check sensor"))
        val fake = object : PostsRepository {
            override suspend fun load(): PostsResult {
                calls++
                return if (calls == 1) {
                    PostsResult.Failure(FailureKind.NETWORK)
                } else PostsResult.Success(posts)
            }
        }
        val vm = PostsViewModel(fake)
        assertEquals(PostsUiState.Loading, vm.ui.value)
        advanceUntilIdle()
        assertEquals(PostsUiState.Error(
            PostsResult.Failure(FailureKind.NETWORK)
        ), vm.ui.value)
        vm.refresh()
        assertEquals(PostsUiState.Loading, vm.ui.value)
        advanceUntilIdle()
        assertEquals(PostsUiState.Content(posts), vm.ui.value)
        assertEquals(2, calls)
    }
}
