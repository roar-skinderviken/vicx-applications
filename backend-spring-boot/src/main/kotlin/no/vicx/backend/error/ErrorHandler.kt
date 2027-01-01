package no.vicx.backend.error

import org.springframework.boot.web.error.ErrorAttributeOptions
import org.springframework.boot.webmvc.error.ErrorAttributes
import org.springframework.boot.webmvc.error.ErrorController
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.context.request.WebRequest

@RestController
class ErrorHandler(
    private val errorAttributes: ErrorAttributes,
) : ErrorController {
    @RequestMapping(ERROR_PATH)
    fun handleError(webRequest: WebRequest): ResponseEntity<ProblemDetail> {
        val attrs = errorAttributes.getErrorAttributes(webRequest, ErrorAttributeOptions.of(ErrorAttributeOptions.Include.STATUS, ErrorAttributeOptions.Include.PATH))

        val status = HttpStatusCode.valueOf(attrs["status"] as Int)
        val path = attrs["path"] as String

        val problemDetail = ApiProblemDetailFactory.create(
            status = status,
            detail = ApiProblemDetailFactory.detailForStatus(status),
            instance = path,
        )

        return ResponseEntity.status(status).body(problemDetail)
    }

    companion object {
        private const val ERROR_PATH = "/error"
    }
}
