package com.example.postreader

data class PostDto(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)
data class Post(
    val id: Int, val authorId: Int,
    val title: String, val body: String
)
enum class FailureKind {NETWORK, HTTP, DATA}
sealed interface PostsResult {
    data class Success(val posts: List<Post>) : PostsResult
    data class Failure(
        val kind: FailureKind, val status: Int? = null
    ) : PostsResult
}
interface PostsRepository {
    suspend fun load() : PostsResult
}