package no.vicx.backend.jwt.github

import org.springframework.cache.annotation.Cacheable
import org.springframework.http.HttpStatus
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException
import org.springframework.security.oauth2.server.resource.introspection.OAuth2IntrospectionException
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector
import org.springframework.stereotype.Component
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClientException

@Component
class GitHubOpaqueTokenIntrospector(
    private val userFetcher: GitHubUserFetcher,
) : OpaqueTokenIntrospector {
    @Cacheable(value = ["GITHUB_OPAQUE_PRINCIPALS"])
    override fun introspect(token: String): OAuth2AuthenticatedPrincipal {
        val user =
            try {
                userFetcher.fetchUser(token)
            } catch (exception: HttpClientErrorException) {
                if (exception.statusCode.value() == HttpStatus.UNAUTHORIZED.value()) {
                    throw BadOpaqueTokenException(INVALID_TOKEN_MESSAGE, exception)
                }
                throw OAuth2IntrospectionException(INTROSPECTION_ERROR_MESSAGE, exception)
            } catch (exception: RestClientException) {
                throw OAuth2IntrospectionException(INTROSPECTION_ERROR_MESSAGE, exception)
            } catch (exception: IllegalStateException) {
                throw OAuth2IntrospectionException(INTROSPECTION_ERROR_MESSAGE, exception)
            }

        return user.toPrincipal()
    }

    private companion object {
        const val INVALID_TOKEN_MESSAGE = "Invalid or expired GitHub access token"
        const val INTROSPECTION_ERROR_MESSAGE = "Error validating GitHub token"
    }
}
