package no.vicx.ktor.util

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import no.vicx.ktor.plugins.respondAuthenticationProblem
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.time.Instant
import java.util.Date

object SecurityTestUtils {
    private val keyPair = KeyPairGenerator
        .getInstance("RSA")
        .apply { initialize(2048) }
        .genKeyPair()

    private val privateKey = keyPair.private as RSAPrivateKey
    private val publicKey = keyPair.public as RSAPublicKey
    private val algorithm: Algorithm = Algorithm.RSA256(publicKey, privateKey)

    const val USERNAME_IN_TEST = "user1"
    const val TEST_AUDIENCE = "test-audience"

    val tokenStringInTest: String = createToken(TEST_AUDIENCE)
    val tokenWithWrongAudienceInTest: String = createToken("another-audience")

    private fun createToken(audience: String): String =
        JWT
            .create()
            .withIssuer("test-issuer")
            .withAudience(audience)
            .withIssuedAt(Date.from(Instant.now()))
            .withExpiresAt(Date.from(Instant.now().plusSeconds(30)))
            .withHeader(mapOf("alg" to "none"))
            .withClaim("sub", USERNAME_IN_TEST)
            .withClaim("roles", listOf("USER"))
            .sign(algorithm)

    fun Application.configureTestSecurity() {
        install(Authentication) {
            jwt {
                realm = "test-realm"
                verifier {
                    JWT
                        .require(algorithm)
                        .withIssuer("test-issuer")
                        .withAudience(TEST_AUDIENCE)
                        .build()
                }
                validate { credential ->
                    JWTPrincipal(credential.payload) // Accept any payload
                }
                challenge { defaultScheme, realm ->
                    call.respondAuthenticationProblem(defaultScheme, realm)
                }
            }
        }
    }
}
