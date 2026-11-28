package com.example.postreader

import com.squareup.moshi.JsonDataException
import com.squareup.moshi.JsonEncodingException
import java.io.EOFException
import java.io.IOException
import kotlinx.coroutines.CancellationException

class RemotePostsRepository(private val api: PostsApi) : PostsRepository {
    override suspend fun load(): PostsResult {
        return try {
            val response = api.getPosts()
            if (!response.isSuccessful) {
                response.errorBody()?.close()
                PostsResult.Failure(FailureKind.HTTP, response.code())
            } else {
                val rows = response.body()
                    ?: throw JsonDataException("Missing response body")
                val ids = mutableSetOf<Int>()
                val posts = rows.map { row ->
                    if (row.id <= 0 || row.userId <= 0 ||
                        row.title.isBlank() || !ids.add(row.id)) {
                        throw JsonDataException("Invalid post record")
                    }
                    Post(row.id, row.userId, row.title.trim(), row.body)
                }
                PostsResult.Success(posts)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (badData: JsonDataException) {
            PostsResult.Failure(FailureKind.DATA)
        } catch (badJson: JsonEncodingException) {
            PostsResult.Failure(FailureKind.DATA)
        } catch (truncatedBody: EOFException) {
            PostsResult.Failure(FailureKind.DATA)
        } catch (network: IOException) {
            PostsResult.Failure(FailureKind.NETWORK)
        }
    }
}
