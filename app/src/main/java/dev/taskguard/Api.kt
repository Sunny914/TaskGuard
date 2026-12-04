package dev.taskguard

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET

data class RemoteTask(val id: Long, val title: String, val completed: Boolean)
interface TodoApi { @GET("todos") suspend fun todos(): List<RemoteTask> }
fun api(url: String = "https://jsonplaceholder.typicode.com/", client: OkHttpClient = OkHttpClient()): TodoApi =
    Retrofit.Builder().baseUrl(url).client(client).addConverterFactory(MoshiConverterFactory.create(
        Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build())).build().create(TodoApi::class.java)

