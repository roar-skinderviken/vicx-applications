package no.vicx.ktor.plugins

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import org.junit.jupiter.api.Test

class StatusPagesTest {
    @Test
    fun `unmatched routes return not-found problem details`() =
        testApplication {
            application {
                configureStatusPage()
            }

            val response = client.get("/missing")
            val responseBody = response.bodyAsText()

            response.status shouldBe HttpStatusCode.NotFound
            response.headers[HttpHeaders.ContentType].orEmpty() shouldContain "application/problem+json"
            responseBody shouldContain """"detail":"Resource not found""""
            responseBody shouldContain """"instance":"/missing""""
        }

    @Test
    fun `unexpected errors return sanitized problem details`() =
        testApplication {
            application {
                configureStatusPage()
                routing {
                    get("/failure") {
                        throw IllegalStateException("internal failure details")
                    }
                }
            }

            val response = client.get("/failure?private=query")
            val responseBody = response.bodyAsText()

            response.status shouldBe HttpStatusCode.InternalServerError
            response.headers[HttpHeaders.ContentType].orEmpty() shouldContain "application/problem+json"
            responseBody shouldContain """"type":"about:blank""""
            responseBody shouldContain """"title":"Internal Server Error""""
            responseBody shouldContain """"detail":"An unexpected error occurred""""
            responseBody shouldContain """"instance":"/failure""""
            responseBody shouldNotContain "internal failure details"
            responseBody shouldNotContain "private=query"
        }
}
