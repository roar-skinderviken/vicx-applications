package no.vicx.backend.jwt.github

import io.kotest.assertions.assertSoftly
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.data.Row4
import io.kotest.data.forAll
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.instanceOf
import no.vicx.backend.jwt.github.GitHubUserFetcher.Companion.SCOPES_HEADER
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.ResponseCreator
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withStatus
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.web.client.HttpClientErrorException

@RestClientTest(GitHubUserFetcher::class)
class GitHubUserFetcherTest(
    mockServer: MockRestServiceServer,
    sut: GitHubUserFetcher,
) : BehaviorSpec({

        Given("fetchUser, mockServer with success response") {
            mockServer
                .expect(requestTo(GitHubUserFetcher.GITHUB_USER_URL))
                .andRespond(createResponseCreator(SUCCESS_BODY, true))

            When("calling fetchUser") {
                (val user, val grantedScopes) = sut.fetchUser("~valid-token~")

                Then("the response should be as expected") {
                    grantedScopes shouldBe "repo, user"

                    assertSoftly(user) {
                        id shouldBe 12345L
                        login shouldBe "john-doe"
                        name shouldBe "John Doe"
                        email shouldBe "john.doe@example.com"
                        avatarUrl shouldBe "https://example.com/avatar.jpg"
                    }
                }
            }
        }

        Given("en GitHub-bruker uten offentlig navn og e-post") {
            mockServer
                .expect(requestTo(GitHubUserFetcher.GITHUB_USER_URL))
                .andRespond(createResponseCreator(NULLABLE_PROFILE_FIELDS_BODY, true))

            When("fetchUser validerer brukeren") {
                val result = sut.fetchUser("~valid-token~")

                Then("login godtas selv om valgfrie profilfelter er null") {
                    result.user.login shouldBe "john-doe"
                    result.user.name shouldBe null
                    result.user.email shouldBe null
                }
            }
        }

        Given("GitHub-respons uten obligatorisk id") {
            mockServer
                .expect(requestTo(GitHubUserFetcher.GITHUB_USER_URL))
                .andRespond(createResponseCreator(MISSING_ID_BODY, true))

            When("fetchUser deserialiserer responsen") {
                val thrown =
                    shouldThrow<IllegalStateException> {
                        sut.fetchUser("~valid-token~")
                    }

                Then("responsen avvises i stedet for å få en standard-id") {
                    (thrown.message?.startsWith("Failed to fetch user: ") shouldBe true)
                }
            }
        }

        Given("fetchUser, failure responses") {
            When("calling fetchUser and response is 401") {
                mockServer
                    .expect(requestTo(GitHubUserFetcher.GITHUB_USER_URL))
                    .andRespond(withStatus(HttpStatusCode.valueOf(HttpStatus.UNAUTHORIZED.value())))

                val thrown =
                    shouldThrow<HttpClientErrorException> {
                        sut.fetchUser("~token~")
                    }

                Then("exception message should be as expected") {
                    thrown.message shouldBe "401 Unauthorized: [no body]"
                }
            }

            When("calling fetchUser with a non-HttpClientErrorException failure") {
                mockServer
                    .expect(requestTo(GitHubUserFetcher.GITHUB_USER_URL))
                    .andRespond { throw RuntimeException("Unexpected error") }

                val thrown =
                    shouldThrow<IllegalStateException> {
                        sut.fetchUser("~token~")
                    }

                Then("exception message should indicate failure to fetch user") {
                    assertSoftly(thrown) {
                        message shouldBe "Failed to fetch user: Unexpected error"
                        cause.shouldNotBeNull()
                        cause shouldBe instanceOf<RuntimeException>()
                        cause?.message shouldBe "Unexpected error"
                    }
                }
            }

            forAll(
                // Funker ikke med SB 4 Row4("JSON object with null field", "{\"id\": null}", true, "User is empty"),
                Row4("Empty response string", "", true, "User is null"),
                Row4("Valid body without scopes header", SUCCESS_BODY, false, "No scopes header found"),
            ) { description, responseBody, addScopesHeader, expectedErrorMessage ->
                When("calling fetchUser: $description") {
                    mockServer.expect(requestTo(GitHubUserFetcher.GITHUB_USER_URL)).andRespond(
                        createResponseCreator(responseBody, addScopesHeader),
                    )

                    val thrown =
                        shouldThrow<IllegalStateException> {
                            sut.fetchUser("~token~")
                        }

                    Then("exception message should be as expected") {
                        thrown.message shouldBe expectedErrorMessage
                    }
                }
            }
        }
    }) {
    private companion object {
        const val SUCCESS_BODY =
            """
            {
                "id": 12345,
                "login": "john-doe",
                "name": "John Doe",
                "email": "john.doe@example.com",
                "avatar_url": "https://example.com/avatar.jpg"
            }
            """.trimIndent()

        const val NULLABLE_PROFILE_FIELDS_BODY =
            """
            {
                "id": 12345,
                "login": "john-doe",
                "name": null,
                "email": null,
                "avatar_url": "https://example.com/avatar.jpg"
            }
            """.trimIndent()

        const val MISSING_ID_BODY =
            """
            {
                "login": "john-doe",
                "name": null,
                "email": null,
                "avatar_url": "https://example.com/avatar.jpg"
            }
            """.trimIndent()

        fun createResponseCreator(
            body: String,
            addScopesHeader: Boolean,
        ): ResponseCreator =
            withSuccess(body, MediaType.APPLICATION_JSON).apply {
                if (addScopesHeader) header(SCOPES_HEADER, "repo, user")
            }
    }
}
