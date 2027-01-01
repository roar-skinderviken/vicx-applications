package no.vicx.backend.error

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.access.AccessDeniedHandler
import tools.jackson.databind.ObjectMapper

internal class ProblemDetailAuthenticationEntryPoint(
    private val objectMapper: ObjectMapper,
) : AuthenticationEntryPoint {
    private val bearerTokenEntryPoint = BearerTokenAuthenticationEntryPoint()

    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException,
    ) {
        bearerTokenEntryPoint.commence(
            request,
            response,
            authException,
        )

        writeProblemDetail(
            response = response,
            request = request,
            status = HttpStatus.UNAUTHORIZED,
            objectMapper = objectMapper,
        )
    }
}

internal class ProblemDetailAccessDeniedHandler(
    private val objectMapper: ObjectMapper,
) : AccessDeniedHandler {
    private val bearerTokenAccessDeniedHandler = BearerTokenAccessDeniedHandler()

    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException,
    ) {
        bearerTokenAccessDeniedHandler.handle(
            request,
            response,
            accessDeniedException,
        )

        writeProblemDetail(
            response = response,
            request = request,
            status = HttpStatus.FORBIDDEN,
            objectMapper = objectMapper,
        )
    }
}

private fun writeProblemDetail(
    response: HttpServletResponse,
    request: HttpServletRequest,
    status: HttpStatus,
    objectMapper: ObjectMapper,
) {
    response.status = status.value()
    response.characterEncoding = Charsets.UTF_8.name()
    response.contentType = MediaType.APPLICATION_PROBLEM_JSON_VALUE
    objectMapper.writeValue(
        response.outputStream,
        ApiProblemDetailFactory.create(
            status = status,
            detail = ApiProblemDetailFactory.detailForStatus(status),
            instance = request.requestURI,
        ),
    )
}
