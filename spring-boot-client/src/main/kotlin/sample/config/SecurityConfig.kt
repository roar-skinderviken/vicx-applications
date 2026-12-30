package sample.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.web.SecurityFilterChain

@Configuration(proxyBeanMethods = false)
class SecurityConfig {
    @Bean
    fun securityFilterChain(
        http: HttpSecurity,
        clientRegistrationRepository: ClientRegistrationRepository,
    ): SecurityFilterChain {
        http {
            authorizeHttpRequests {
                authorize("/webjars/**", permitAll)
                authorize("/assets/**", permitAll)
                authorize("/jwks", permitAll)
                authorize("/logged-out", permitAll)
                authorize("/", permitAll)
                authorize("/index", permitAll)
                authorize(access = authenticated)
            }
            oauth2Login {
                loginPage = "/oauth2/authorization/messaging-client-oidc"
            }
            oauth2Client {}
            logout {
                logoutSuccessHandler =
                    OidcClientInitiatedLogoutSuccessHandler(clientRegistrationRepository).apply {
                        setPostLogoutRedirectUri("{baseUrl}/logged-out")
                    }
            }
        }
        return http.build()
    }
}
