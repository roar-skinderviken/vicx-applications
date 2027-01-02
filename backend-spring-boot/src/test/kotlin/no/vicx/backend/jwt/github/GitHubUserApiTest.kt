package no.vicx.backend.jwt.github

import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import no.vicx.backend.config.DeclarativeClientTestBase
import no.vicx.backend.config.GITHUB_HTTP_SERVICE_GROUP
import org.junit.jupiter.api.Test
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.test.web.client.match.MockRestRequestMatchers.header
import org.springframework.test.web.client.match.MockRestRequestMatchers.method
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess

@RestClientTest(GitHubUserApi::class)
class GitHubUserApiTest(
    private val sut: GitHubUserApi,
) : DeclarativeClientTestBase(GITHUB_HTTP_SERVICE_GROUP) {
    @Test
    fun `sends authorization header and returns user and scopes`() {
        // Arrange
        server
            .expect(requestTo("http://github-api/user"))
            .andExpect(method(HttpMethod.GET))
            .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-token"))
            .andRespond(
                withSuccess(
                    """{"id":12345,"login":"test-user"}""".trimIndent(),
                    MediaType.APPLICATION_JSON,
                ).apply {
                    header("X-OAuth-Scopes", "repo, user")
                },
            )

        // Act
        val response = sut.fetchUser("Bearer test-token")

        // Assert
        val userVm = response.body.shouldNotBeNull()
        userVm.login shouldBe "test-user"
        response.headers.getFirst(GitHubUserFetcher.SCOPES_HEADER) shouldBe "repo, user"
    }
}
