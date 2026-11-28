package com.example.postreader

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

interface PostsApi {
    @GET("posts")
    suspend fun getPosts(): Response<List<PostDto>>
}
fun createPostsApi(baseUrl: String, client: OkHttpClient): PostsApi {
    val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(PostsApi::class.java)
}
object AppContainer{
    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .build()
    }
    val repository: PostsRepository by lazy{
        RemotePostsRepository(createPostsApi(
            "https://jsonplaceholder.typicode.com/", client
        ))
    }
}