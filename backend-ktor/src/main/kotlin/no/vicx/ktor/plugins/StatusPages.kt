package no.vicx.ktor.plugins

import com.expediagroup.graphql.server.ktor.defaultGraphQLStatusPages
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.auth.HttpAuthHeader
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.plugins.requestvalidation.RequestValidationException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.path
import io.ktor.server.response.respondText
import kotlinx.serialization.json.Json
import no.vicx.ktor.error.ApiProblemDetail

const val VALIDATION_ERROR = "Validation failed"
private const val PROBLEM_TYPE = "about:blank"

fun Application.configureStatusPage() {
    install(StatusPages) {
        status(
            HttpStatusCode.BadRequest,
            HttpStatusCode.Unauthorized,
            HttpStatusCode.Forbidden,
            HttpStatusCode.NotFound,
            HttpStatusCode.InternalServerError,
        ) { call, status ->
            if (!call.request.path().startsWith("/graphql")) {
                call.respondProblemDetail(status)
            }
        }

        exception<NotFoundException> { call, _ ->
            call.respondProblemDetail(HttpStatusCode.NotFound)
        }

        exception<RequestValidationException> { call, cause ->
            call.respondProblemDetail(
                status = HttpStatusCode.BadRequest,
                detail = VALIDATION_ERROR,
                validationErrors =
                    cause.reasons.associateBy { errorMessage ->
                        errorMessage
                            .split(" ")
                            .first()
                            .replaceFirstChar { it.lowercase() }
                    },
            )
        }

        exception<BadRequestException> { call, _ ->
            call.respondProblemDetail(HttpStatusCode.BadRequest)
        }

        exception<Throwable> { call, _ ->
            if (call.request.path().startsWith("/graphql")) {
                defaultGraphQLStatusPages()
            } else {
                call.respondProblemDetail(HttpStatusCode.InternalServerError)
            }
        }
    }
}

suspend fun ApplicationCall.respondProblemDetail(
    status: HttpStatusCode,
    detail: String = detailForStatus(status),
    validationErrors: Map<String, String>? = null,
) {
    val problemDetail = ApiProblemDetail(
        type = PROBLEM_TYPE,
        title = status.description.ifBlank { "HTTP error" },
        status = status.value,
        detail = detail,
        instance = request.path(),
        validationErrors = validationErrors,
    )

    respondText(
        text = Json.encodeToString(problemDetail),
        contentType = ContentType("application", "problem+json"),
        status = status,
    )
}

suspend fun ApplicationCall.respondAuthenticationProblem(
    defaultScheme: String,
    realm: String,
) {
    response.headers.append(
        HttpHeaders.WWWAuthenticate,
        HttpAuthHeader.Parameterized(defaultScheme, mapOf("realm" to realm)).render(),
    )
    respondProblemDetail(HttpStatusCode.Unauthorized)
}

private fun detailForStatus(status: HttpStatusCode): String =
    when (status.value) {
        HttpStatusCode.BadRequest.value -> "The request contains invalid data"
        HttpStatusCode.Unauthorized.value -> "Authentication is required"
        HttpStatusCode.Forbidden.value -> "Access is denied"
        HttpStatusCode.NotFound.value -> "Resource not found"
        HttpStatusCode.InternalServerError.value -> "An unexpected error occurred"
        else -> "The request could not be processed"
    }
