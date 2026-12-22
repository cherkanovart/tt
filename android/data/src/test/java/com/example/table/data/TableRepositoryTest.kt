package com.example.table.data

import com.example.table.domain.TableGenerationException
import com.example.table.domain.TableSize
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TableRepositoryTest {
    @Test
    fun postsTheRequestedDimensionsAndDecodesCellsInRowOrder() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse().setBody("""{"cells":[["Apple","Pear","Fig"],["Kiwi","Fig","Lime"]]}"""),
            )
            server.start()
            val repository = HttpTableRepository(server.url("/").toUrl())

            val table = repository.generate(TableSize(rows = 2, columns = 3))

            assertEquals(
                listOf(listOf("Apple", "Pear", "Fig"), listOf("Kiwi", "Fig", "Lime")),
                table.cells,
            )
            val request = server.takeRequest()
            assertEquals("POST", request.method)
            assertEquals("/table", request.path)
            assertEquals("application/json", request.getHeader("Content-Type")?.substringBefore(';'))
            assertEquals(
                Json.parseToJsonElement("""{"columns":3,"rows":2}"""),
                Json.parseToJsonElement(request.body.readUtf8()),
            )
        }
    }

    @Test
    fun rejectsMalformedJsonAndCellsWithTheWrongShapeOrType() = runBlocking {
        MockWebServer().use { server ->
            server.start()
            val repository = HttpTableRepository(server.url("/").toUrl())
            for (body in listOf(
                """{"cells":[["Apple","Pear","Fig"]]}""",
                """{"cells":[["Apple","Pear","Fig"],["Kiwi"]]}""",
                """{"cells":[["Apple","Pear",42],["Kiwi","Fig","Lime"]]}""",
                """{"cells":[not json]}""",
            )) {
                server.enqueue(MockResponse().setBody(body))
                assertFailsWith<TableGenerationException>(body) { repository.generate(TableSize(rows = 2, columns = 3)) }
            }
        }
    }

    @Test
    fun surfacesHttpErrorsWithoutFollowingRedirects() = runBlocking {
        MockWebServer().use { server ->
            server.start()
            val repository = HttpTableRepository(server.url("/").toUrl())
            server.enqueue(MockResponse().setResponseCode(400).setBody("""{"error":"Invalid input"}"""))
            server.enqueue(
                MockResponse().setResponseCode(302).addHeader("Location", server.url("/other")),
            )
            server.enqueue(MockResponse().setBody("""{"cells":[["Apple"]]}"""))

            assertFailsWith<TableGenerationException> { repository.generate(TableSize(rows = 1, columns = 1)) }
            assertFailsWith<TableGenerationException> { repository.generate(TableSize(rows = 1, columns = 1)) }
            assertEquals(2, server.requestCount)
        }
    }
}
