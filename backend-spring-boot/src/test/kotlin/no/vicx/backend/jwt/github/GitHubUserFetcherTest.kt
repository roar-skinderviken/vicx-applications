package no.vicx.backend.jwt.github

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import no.vicx.backend.jwt.JwtUtils.BEARER_PREFIX
import no.vicx.backend.jwt.github.GitHubUserFetcher.Companion.SCOPES_HEADER
import no.vicx.backend.jwt.github.vm.GitHubUserVm
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

class GitHubUserFetcherTest :
    StringSpec({
        "fetches GitHub user and sends token as Bearer header" {
            // Arrange
            val token = "~valid-token~"
            val user =
                GitHubUserVm(
                    id = 12345L,
                    login = "john-doe",
                    name = "John Doe",
                    email = "john.doe@example.com",
                    avatarUrl = "https://example.com/avatar.jpg",
                )
            val api = mockk<GitHubUserApi>()
            every { api.fetchUser("$BEARER_PREFIX$token") } returns
                ResponseEntity
                    .ok()
                    .header(SCOPES_HEADER, "repo, user")
                    .body(user)
            val sut = GitHubUserFetcher(api)

            // Act
            (val user1 = user, val grantedScopes, val token1 = token) = sut.fetchUser(token)

            // Assert
            user1 shouldBe user
            grantedScopes shouldBe "repo, user"
            token1 shouldBe token
            verify(exactly = 1) { api.fetchUser("$BEARER_PREFIX$token") }
        }

        "rejects response without a user" {
            // Arrange
            val token = "~valid-token~"
            val api = mockk<GitHubUserApi>()
            every { api.fetchUser("$BEARER_PREFIX$token") } returns
                ResponseEntity
                    .status(HttpStatus.OK)
                    .build()

            val sut = GitHubUserFetcher(api)

            // Act
            val thrown =
                shouldThrow<IllegalStateException> {
                    sut.fetchUser(token)
                }

            // Assert
            thrown.message shouldBe "User is null"
            verify(exactly = 1) { api.fetchUser("$BEARER_PREFIX$token") }
        }

        "rejects an empty user" {
            // Arrange
            val token = "~valid-token~"
            val api = mockk<GitHubUserApi>()
            every { api.fetchUser("$BEARER_PREFIX$token") } returns
                ResponseEntity
                    .ok()
                    .header(SCOPES_HEADER, "repo, user")
                    .body(GitHubUserVm(id = 0L))
            val sut = GitHubUserFetcher(api)

            // Act
            val thrown =
                shouldThrow<IllegalStateException> {
                    sut.fetchUser(token)
                }

            // Assert
            thrown.message shouldBe "User is empty"
            verify(exactly = 1) { api.fetchUser("$BEARER_PREFIX$token") }
        }

        "rejects response without scopes header" {
            // Arrange
            val token = "~valid-token~"
            val api = mockk<GitHubUserApi>()
            every { api.fetchUser("$BEARER_PREFIX$token") } returns ResponseEntity.ok(
                GitHubUserVm(id = 12345L, login = "john-doe"),
            )
            val sut = GitHubUserFetcher(api)

            // Act
            val thrown =
                shouldThrow<IllegalStateException> {
                    sut.fetchUser(token)
                }

            // Assert
            thrown.message shouldBe "No scopes header found"
            verify(exactly = 1) { api.fetchUser("$BEARER_PREFIX$token") }
        }

        "propagates API errors" {
            // Arrange
            val token = "~invalid-token~"
            val api = mockk<GitHubUserApi>()
            val failure = IllegalStateException("GitHub request failed")
            every { api.fetchUser("$BEARER_PREFIX$token") } throws failure
            val sut = GitHubUserFetcher(api)

            // Act
            val thrown =
                shouldThrow<IllegalStateException> {
                    sut.fetchUser(token)
                }

            // Assert
            thrown shouldBe failure
            verify(exactly = 1) { api.fetchUser("$BEARER_PREFIX$token") }
        }
    })
