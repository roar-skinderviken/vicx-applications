package no.vicx.backend.user.service

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import no.vicx.backend.user.client.RecaptchaApi
import no.vicx.backend.user.vm.RecaptchaResponseVm
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

class RecaptchaServiceTest :
    StringSpec({
        "returns true when reCAPTCHA accepts the token" {
            // Arrange
            val api = mockk<RecaptchaApi>()
            every { api.verify(TEST_SECRET, TOKEN_IN_TEST) } returns
                ResponseEntity.ok(RecaptchaResponseVm(success = true))
            val sut = RecaptchaService(api, TEST_SECRET)

            // Act
            val result = sut.verifyToken(TOKEN_IN_TEST)

            // Assert
            result shouldBe true
            verify(exactly = 1) { api.verify(TEST_SECRET, TOKEN_IN_TEST) }
        }

        "returns false when reCAPTCHA rejects the token" {
            // Arrange
            val api = mockk<RecaptchaApi>()
            every { api.verify(TEST_SECRET, TOKEN_IN_TEST) } returns
                ResponseEntity.ok(RecaptchaResponseVm(success = false))
            val sut = RecaptchaService(api, TEST_SECRET)

            // Act
            val result = sut.verifyToken(TOKEN_IN_TEST)

            // Assert
            result shouldBe false
            verify(exactly = 1) { api.verify(TEST_SECRET, TOKEN_IN_TEST) }
        }

        "returns false when the response body is missing" {
            // Arrange
            val api = mockk<RecaptchaApi>()
            every { api.verify(TEST_SECRET, TOKEN_IN_TEST) } returns
                ResponseEntity.status(HttpStatus.OK).build()

            val sut = RecaptchaService(api, TEST_SECRET)

            // Act
            val result = sut.verifyToken(TOKEN_IN_TEST)

            // Assert
            result shouldBe false
            verify(exactly = 1) { api.verify(TEST_SECRET, TOKEN_IN_TEST) }
        }

        "propagates API failures" {
            // Arrange
            val api = mockk<RecaptchaApi>()
            val failure = IllegalStateException("reCAPTCHA request failed")
            every { api.verify(TEST_SECRET, TOKEN_IN_TEST) } throws failure
            val sut = RecaptchaService(api, TEST_SECRET)

            // Act
            val thrown = shouldThrow<IllegalStateException> {
                sut.verifyToken(TOKEN_IN_TEST)
            }

            // Assert
            thrown shouldBe failure
            verify(exactly = 1) { api.verify(TEST_SECRET, TOKEN_IN_TEST) }
        }
    }) {
    private companion object {
        const val TEST_SECRET = "~recaptcha-secret~"
        const val TOKEN_IN_TEST = "~token~"
    }
}
