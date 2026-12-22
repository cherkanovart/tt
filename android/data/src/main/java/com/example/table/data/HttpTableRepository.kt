package com.example.table.data

import com.example.table.domain.GeneratedTable
import com.example.table.domain.TableGenerationException
import com.example.table.domain.TableRepository
import com.example.table.domain.TableSize
import java.io.IOException
import java.net.URL
import java.util.concurrent.TimeUnit
import kotlinx.serialization.Serializable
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

    override suspend fun generate(size: TableSize): GeneratedTable =
        try {
            val response = api.generate(TableRequest(size.rows, size.columns))
            if (response.code() != HTTP_OK) {
                response.errorBody()?.close()
                throw IOException("Table request returned HTTP ${response.code()}")
            }
            val cells = response.body()?.cells ?: throw IOException("Missing table response")
            GeneratedTable(size, cells)
        } catch (error: IOException) {
            throw TableGenerationException(error)
        } catch (error: IllegalArgumentException) {
            throw TableGenerationException(error)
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
