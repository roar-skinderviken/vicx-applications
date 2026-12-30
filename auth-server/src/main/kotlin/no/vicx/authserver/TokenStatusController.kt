package no.vicx.authserver

import org.springframework.http.CacheControl
import org.springframework.http.ResponseEntity
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class TokenStatusController(
    private val authorizationService: OAuth2AuthorizationService,
) {
    @GetMapping("token-status")
    fun tokenStatus(
        @RequestParam token: String,
    ): ResponseEntity<String> {
        val accessToken =
            authorizationService.findByToken(token, OAuth2TokenType.ACCESS_TOKEN)?.accessToken
                ?: return ResponseEntity
                    .notFound()
                    .cacheControl(CacheControl.noStore())
                    .build()

        val status = if (accessToken.isInvalidated) "Token isInvalidated" else "Token not invalidated"
        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.noStore())
            .body(status)
    }
}
