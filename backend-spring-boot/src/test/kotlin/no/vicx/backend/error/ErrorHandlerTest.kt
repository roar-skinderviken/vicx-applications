package no.vicx.backend.error

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import org.springframework.boot.webmvc.error.ErrorAttributes
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.web.context.request.ServletWebRequest
import java.net.URI

class ErrorHandlerTest :
    StringSpec({
        "returns a generic ProblemDetail for an error dispatch" {
            val errorAttributes = mockk<ErrorAttributes>()
            val request = ServletWebRequest(MockHttpServletRequest("GET", "/api/missing"))
            every { errorAttributes.getErrorAttributes(any(), any()) } returns
                mapOf(
                    "status" to 404,
                    "path" to "/api/missing",
                )

            val response = ErrorHandler(errorAttributes).handleError(request)
            val problemDetail = requireNotNull(response.body)

            response.statusCode.value() shouldBe 404
            problemDetail.status shouldBe 404
            problemDetail.title shouldBe "Not Found"
            problemDetail.detail shouldBe "Resource not found"
            problemDetail.instance shouldBe URI.create("/api/missing")
        }
    })
