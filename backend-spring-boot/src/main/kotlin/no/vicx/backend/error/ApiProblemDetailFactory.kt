package no.vicx.backend.error

import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import java.net.URI

internal object ApiProblemDetailFactory {
    fun create(
        status: HttpStatusCode,
        detail: String,
        instance: String?,
    ): ProblemDetail {
        val problemDetail = ProblemDetail.forStatusAndDetail(
            status,
            detail,
        )

        problemDetail.title = HttpStatus
            .resolve(status.value())
            ?.reasonPhrase ?: "HTTP error"

        problemDetail.instance = instance
            ?.takeIf(String::isNotBlank)
            ?.let(URI::create)

        return problemDetail
    }

    fun detailForStatus(status: HttpStatusCode): String =
        when (status.value()) {
            HttpStatus.BAD_REQUEST.value() -> "The request contains invalid data"
            HttpStatus.UNAUTHORIZED.value() -> "Authentication is required"
            HttpStatus.FORBIDDEN.value() -> "Access is denied"
            HttpStatus.NOT_FOUND.value() -> "Resource not found"
            HttpStatus.INTERNAL_SERVER_ERROR.value() -> "An unexpected error occurred"
            else -> "The request could not be processed"
        }
}
