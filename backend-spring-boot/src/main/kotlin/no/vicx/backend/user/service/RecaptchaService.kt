package no.vicx.backend.user.service

import no.vicx.backend.user.client.RecaptchaApi
import org.springframework.beans.factory.annotation.Value
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service

@Service
class RecaptchaService(
    private val recaptchaApi: RecaptchaApi,
    @Value($$"${recaptcha.secret}") private val recaptchaSecret: String,
) {
    /**
     * Validates a reCAPTCHA token against the Google reCAPTCHA verification service.
     *
     *
     * This method checks the provided reCAPTCHA token by sending a request to Google's
     * verification API. The result is cached using the token as the cache key to avoid
     * redundant verification calls for the same token.
     *
     *
     * @param token the reCAPTCHA token to validate
     * @return `true` if the token is valid and verified by Google; `false` otherwise
     */
    @Cacheable("RECAPTCHA_TOKENS")
    fun verifyToken(token: String): Boolean {
        val recaptchaResponse = recaptchaApi.verify(
            secret = recaptchaSecret,
            response = token,
        )

        return recaptchaResponse.body?.success ?: false
    }
}
