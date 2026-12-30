package no.vicx.authserver

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import org.springframework.http.HttpStatus
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType

class TokenStatusControllerTest :
    FunSpec({
        test("ukjent token gir 404 uten mellomlagring") {
            val authorizationService = mockk<OAuth2AuthorizationService>()
            val token = "test-token"
            every { authorizationService.findByToken(token, OAuth2TokenType.ACCESS_TOKEN) } returns null
            val controller = TokenStatusController(authorizationService)

            val response = controller.tokenStatus(token)

            response.statusCode shouldBe HttpStatus.NOT_FOUND
            response.headers.cacheControl shouldBe "no-store"
        }
    })
