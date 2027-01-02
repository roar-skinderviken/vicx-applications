package no.vicx.backend.jwt.github

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import no.vicx.backend.jwt.github.GitHubTestUtils.githubUserInTest
import no.vicx.backend.jwt.github.vm.GitHubUserResponseVm
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException
import org.springframework.security.oauth2.server.resource.introspection.OAuth2IntrospectionException
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.ResourceAccessException

class GitHubOpaqueTokenIntrospectorTest :
    StringSpec({
        "returns principal for a valid GitHub token" {
            // Arrange
            val token = "~valid-token~"
            val userFetcher = mockk<GitHubUserFetcher>()
            every { userFetcher.fetchUser(token) } returns
                GitHubUserResponseVm(
                    user = githubUserInTest,
                    grantedScopes = "repo, user",
                    token = token,
                )
            val sut = GitHubOpaqueTokenIntrospector(userFetcher)

            // Act
            val principal = sut.introspect(token)

            // Assert
            principal.name shouldBe githubUserInTest.login
            verify(exactly = 1) { userFetcher.fetchUser(token) }
        }

        "maps HTTP 401 to BadOpaqueTokenException" {
            // Arrange
            val token = "~invalid-token~"
            val failure = httpClientError(HttpStatus.UNAUTHORIZED)
            val sut = introspectorFailingWith(token, failure)

            // Act
            val thrown =
                shouldThrow<BadOpaqueTokenException> {
                    sut.introspect(token)
                }

            // Assert
            thrown.message shouldBe "Invalid or expired GitHub access token"
        }

        listOf(HttpStatus.FORBIDDEN, HttpStatus.TOO_MANY_REQUESTS).forEach { status ->
            "maps HTTP $status to an introspection service error" {
                // Arrange
                val token = "~valid-token~"
                val failure = httpClientError(status)
                val sut = introspectorFailingWith(token, failure)

                // Act
                val thrown =
                    shouldThrow<OAuth2IntrospectionException> {
                        sut.introspect(token)
                    }

                // Assert
                thrown.message shouldBe "Error validating GitHub token"
                thrown::class shouldBe OAuth2IntrospectionException::class
            }
        }

        "maps upstream server errors to introspection service errors" {
            // Arrange
            val token = "~valid-token~"
            val failure =
                HttpServerErrorException.create(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    HttpStatus.SERVICE_UNAVAILABLE.reasonPhrase,
                    HttpHeaders.EMPTY,
                    ByteArray(0),
                    null,
                )
            val sut = introspectorFailingWith(token, failure)

            // Act
            val thrown =
                shouldThrow<OAuth2IntrospectionException> {
                    sut.introspect(token)
                }

            // Assert
            thrown.message shouldBe "Error validating GitHub token"
            thrown::class shouldBe OAuth2IntrospectionException::class
        }

        "maps connection failures to introspection service errors" {
            // Arrange
            val token = "~valid-token~"
            val failure = ResourceAccessException("Connection timed out")
            val sut = introspectorFailingWith(token, failure)

            // Act
            val thrown =
                shouldThrow<OAuth2IntrospectionException> {
                    sut.introspect(token)
                }

            // Assert
            thrown.message shouldBe "Error validating GitHub token"
            thrown::class shouldBe OAuth2IntrospectionException::class
        }

        "maps invalid upstream responses to introspection service errors" {
            // Arrange
            val token = "~valid-token~"
            val failure = IllegalStateException("User is null")
            val sut = introspectorFailingWith(token, failure)

            // Act
            val thrown =
                shouldThrow<OAuth2IntrospectionException> {
                    sut.introspect(token)
                }

            // Assert
            thrown.message shouldBe "Error validating GitHub token"
            thrown::class shouldBe OAuth2IntrospectionException::class
        }

        "propagates unexpected runtime failures unchanged" {
            // Arrange
            val token = "~valid-token~"
            val failure = IllegalArgumentException("Unexpected application failure")
            val sut = introspectorFailingWith(token, failure)

            // Act
            val thrown =
                shouldThrow<IllegalArgumentException> {
                    sut.introspect(token)
                }

            // Assert
            thrown shouldBe failure
        }

        "propagates fatal errors unchanged" {
            // Arrange
            val token = "~valid-token~"
            val failure = AssertionError("Fatal failure")
            val sut = introspectorFailingWith(token, failure)

            // Act
            val thrown =
                shouldThrow<AssertionError> {
                    sut.introspect(token)
                }

            // Assert
            thrown shouldBe failure
        }
    }) {
    companion object {
        private fun introspectorFailingWith(
            token: String,
            failure: Throwable,
        ): GitHubOpaqueTokenIntrospector {
            val userFetcher = mockk<GitHubUserFetcher>()
            every { userFetcher.fetchUser(token) } throws failure
            return GitHubOpaqueTokenIntrospector(userFetcher)
        }

        private fun httpClientError(status: HttpStatus) =
            HttpClientErrorException.create(
                status,
                status.reasonPhrase,
                HttpHeaders.EMPTY,
                ByteArray(0),
                null,
            )
    }
}
