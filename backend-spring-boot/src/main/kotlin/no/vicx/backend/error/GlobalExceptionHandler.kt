package no.vicx.backend.error

import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.ServletWebRequest
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {
    override fun handleMethodArgumentNotValid(
        exception: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val problemDetail = ApiProblemDetailFactory
            .create(
                status = status,
                detail = VALIDATION_ERROR_DETAIL,
                instance = requestPath(request),
            ).apply {
                setProperty(
                    VALIDATION_ERRORS_PROPERTY,
                    exception.bindingResult.fieldErrors
                        .associate { it.field to (it.defaultMessage ?: "Unknown error") },
                )
            }

        return super.handleExceptionInternal(
            exception,
            problemDetail,
            headers,
            status,
            request,
        )
    }

    override fun handleExceptionInternal(
        exception: Exception,
        body: Any?,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val problemDetail = ApiProblemDetailFactory.create(
            status = status,
            detail = ApiProblemDetailFactory.detailForStatus(status),
            instance = requestPath(request),
        )

        return super.handleExceptionInternal(
            exception,
            problemDetail,
            headers,
            status,
            request,
        )
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolationException(
        exception: ConstraintViolationException,
        request: HttpServletRequest,
    ): ResponseEntity<ProblemDetail> {
        val problemDetail = ApiProblemDetailFactory
            .create(
                status = HttpStatus.BAD_REQUEST,
                detail = VALIDATION_ERROR_DETAIL,
                instance = request.servletPath,
            ).apply {
                setProperty(
                    VALIDATION_ERRORS_PROPERTY,
                    exception.constraintViolations
                        .associate { (it.propertyPath.last().name ?: FALLBACK_PROPERTY_PATH) to it.message },
                )
            }

        return ResponseEntity.badRequest().body(problemDetail)
    }

    private fun requestPath(request: WebRequest): String? = (request as? ServletWebRequest)?.request?.requestURI

    companion object {
        const val VALIDATION_ERROR_DETAIL = "Validation failed"
        const val VALIDATION_ERRORS_PROPERTY = "validationErrors"
        const val FALLBACK_PROPERTY_PATH = "ROOT"
    }
}
