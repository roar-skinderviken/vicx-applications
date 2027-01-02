package no.vicx.backend.user.client

import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldNotBeNull
import no.vicx.backend.config.DeclarativeClientTestBase
import no.vicx.backend.config.RECAPTCHA_HTTP_SERVICE_GROUP
import org.junit.jupiter.api.Test
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.test.web.client.match.MockRestRequestMatchers.method
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess

@RestClientTest(RecaptchaApi::class)
class RecaptchaApiTest(
    private val sut: RecaptchaApi,
) : DeclarativeClientTestBase(RECAPTCHA_HTTP_SERVICE_GROUP) {
    @Test
    fun `sends secret and token as query parameters`() {
        // Arrange
        server
            .expect(requestTo("http://recaptcha-api/siteverify?secret=test-secret&response=test-token"))
            .andExpect(method(HttpMethod.POST))
            .andRespond(withSuccess("""{"success":true}""", MediaType.APPLICATION_JSON))

        // Act
        val response = sut.verify(secret = "test-secret", response = "test-token")

        // Assert
        val responseVm = response.body.shouldNotBeNull()
        responseVm.success.shouldBeTrue()
    }
}
