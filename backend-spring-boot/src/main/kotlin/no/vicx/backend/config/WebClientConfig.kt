package no.vicx.backend.config

import io.netty.channel.ChannelOption
import io.netty.handler.timeout.ReadTimeoutHandler
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.ReactorResourceFactory
import org.springframework.http.client.reactive.ClientHttpConnector
import org.springframework.http.client.reactive.ReactorClientHttpConnector
import reactor.netty.http.client.HttpClient
import java.time.Duration
import java.util.concurrent.TimeUnit

@Configuration(proxyBeanMethods = false)
class WebClientConfig {
    @Bean
    fun reactorResourceFactory() = ReactorResourceFactory()

    @Bean
    fun clientHttpConnector(
        resourceFactory: ReactorResourceFactory,
        @Value($$"${spring.http.clients.connect-timeout}") connectTimeout: Duration,
        @Value($$"${spring.http.clients.read-timeout}") readTimeout: Duration,
    ): ClientHttpConnector {
        val httpClient = HttpClient
            .create(resourceFactory.connectionProvider)
            .runOn(resourceFactory.loopResources)
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeout.toMillis().toInt())
            .doOnConnected { connection ->
                connection.addHandlerLast(
                    ReadTimeoutHandler(readTimeout.toMillis(), TimeUnit.MILLISECONDS),
                )
            }

        return ReactorClientHttpConnector(httpClient)
    }
}
