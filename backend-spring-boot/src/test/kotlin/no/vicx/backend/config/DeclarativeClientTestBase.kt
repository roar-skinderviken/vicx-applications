package no.vicx.backend.config

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.springframework.test.context.TestConstructor
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.client.MockRestServiceServer

@Import(DeclarativeClientTestConfig::class, RestClientConfig::class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@TestPropertySource(
    properties = [
        "spring.http.serviceclient.recaptcha-api.base-url=http://recaptcha-api",
        "spring.http.serviceclient.github-api.base-url=http://github-api",
        "spring.test.restclient.mockrestserviceserver.enabled=false",
    ],
)
abstract class DeclarativeClientTestBase(
    private val group: String,
) {
    @Autowired
    private lateinit var testConfig: DeclarativeClientTestConfig

    lateinit var server: MockRestServiceServer

    @BeforeEach
    fun resetServer() {
        server = testConfig.getMock(group)
        server.reset()
    }

    @AfterEach
    fun verifyServer() = server.verify()
}
