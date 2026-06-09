package com.example.jobportal.network

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// ─── Data model returned by the online API ────────────────────────────────────
/**
 * We use JSONPlaceholder (free public REST API) as a mock for job listings.
 * Each "post" is treated as a job for demonstration.
 * Demonstrates: Networking with Android using Retrofit (Cycle-2)
 */
data class OnlineJob(
    @SerializedName("id")    val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("body")  val body: String
)

// ─── API Interface ────────────────────────────────────────────────────────────
interface JobApiService {
    @GET("posts")
    suspend fun getOnlineJobs(): List<OnlineJob>
}

// ─── Retrofit Singleton ───────────────────────────────────────────────────────
object RetrofitClient {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    val apiService: JobApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JobApiService::class.java)
    }
}
