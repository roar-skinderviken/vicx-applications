package no.vicx.backend.config

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.core.env.Environment
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer

@TestConfiguration(proxyBeanMethods = false)
class DeclarativeClientTestConfig {
    private val mockServers = mutableMapOf<String, MockRestServiceServer>()

    @Bean
    fun mockServerConfigurer(environment: Environment) =
        RestClientHttpServiceGroupConfigurer { groups ->
            groups.forEachClient { group, builder ->
                val baseUrl = environment.getRequiredProperty("spring.http.serviceclient.${group.name()}.base-url")
                builder.baseUrl(baseUrl)
                mockServers[group.name()] = MockRestServiceServer.bindTo(builder).build()
            }
        }

    fun getMock(group: String): MockRestServiceServer =
        mockServers[group]
            ?: error("No mock for group '$group'")
}
