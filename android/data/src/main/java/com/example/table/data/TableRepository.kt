package com.example.table.data

import java.io.IOException
import java.net.URL
import java.util.concurrent.TimeUnit
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

private const val HTTP_OK = 200
private val TableJson = Json { ignoreUnknownKeys = true }

fun interface TableRepository {
    suspend fun generate(rows: Int, columns: Int): List<List<String>>
}

class HttpTableRepository(baseUrl: URL) : TableRepository {
    private val api = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(
            OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .followRedirects(false)
                .retryOnConnectionFailure(false)
                .build(),
        )
        .addConverterFactory(TableJson.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(TableApi::class.java)

    override suspend fun generate(rows: Int, columns: Int): List<List<String>> {
        val response = try {
            api.generate(TableRequest(rows, columns))
        } catch (error: SerializationException) {
            throw IOException("Invalid table response", error)
        }

        if (response.code() != HTTP_OK) {
            response.errorBody()?.close()
            throw IOException("Table request returned HTTP ${response.code()}")
        }

        val cells = response.body()?.cells ?: throw IOException("Missing table response")
        if (cells.size != rows || cells.any { it.size != columns }) {
            throw IOException("Unexpected table dimensions")
        }
        return cells
    }
}

private interface TableApi {
    @POST("table")
    suspend fun generate(@Body request: TableRequest): Response<TableResponse>
}

@Serializable
private data class TableRequest(val rows: Int, val columns: Int)

@Serializable
private data class TableResponse(val cells: List<List<String>>)
