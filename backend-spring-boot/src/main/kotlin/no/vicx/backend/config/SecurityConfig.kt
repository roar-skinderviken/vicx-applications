package no.vicx.backend.config

import jakarta.servlet.http.HttpServletRequest
import no.vicx.backend.error.ProblemDetailAccessDeniedHandler
import no.vicx.backend.error.ProblemDetailAuthenticationEntryPoint
import no.vicx.backend.jwt.JwtUtils
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.AuthenticationManagerResolver
import org.springframework.security.authentication.ProviderManager
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider
import org.springframework.security.oauth2.server.resource.authentication.OpaqueTokenAuthenticationProvider
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import tools.jackson.databind.ObjectMapper

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig {
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun corsConfigurer(): WebMvcConfigurer =
        object : WebMvcConfigurer {
            override fun addCorsMappings(registry: CorsRegistry) {
                registry
                    .addMapping("/**")
                    .allowedOrigins("http://localhost:3000")
                    .allowedMethods("GET", "POST", "OPTIONS", "HEAD")
            }
        }

    // https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/multitenancy.html#oauth2reourceserver-opaqueandjwt
    @Bean
    fun tokenAuthenticationManagerResolver(
        jwtDecoder: JwtDecoder,
        opaqueTokenIntrospector: OpaqueTokenIntrospector,
        jwtAuthenticationConverter: JwtAuthenticationConverter,
    ): AuthenticationManagerResolver<HttpServletRequest> {
        val jwtProviderManager =
            ProviderManager(
                JwtAuthenticationProvider(jwtDecoder).apply {
                    setJwtAuthenticationConverter(jwtAuthenticationConverter)
                },
            )

        val opaqueTokenProviderManager =
            ProviderManager(
                OpaqueTokenAuthenticationProvider(opaqueTokenIntrospector),
            )

        return AuthenticationManagerResolver { request ->
            if (JwtUtils.detectJwtToken(request)) {
                jwtProviderManager
            } else {
                opaqueTokenProviderManager
            }
        }
    }

    @Bean
    fun securityFilterChain(
        http: HttpSecurity,
        tokenAuthenticationManagerResolver: AuthenticationManagerResolver<HttpServletRequest>,
        objectMapper: ObjectMapper,
    ): SecurityFilterChain {
        val problemDetailAuthenticationEntryPoint = ProblemDetailAuthenticationEntryPoint(objectMapper)
        val problemDetailAccessDeniedHandler = ProblemDetailAccessDeniedHandler(objectMapper)

        http {
            sessionManagement {
                sessionCreationPolicy = SessionCreationPolicy.STATELESS
            }
            csrf { disable() }
            cors {}
            formLogin { disable() }
            authorizeHttpRequests {
                authorize(EndpointRequest.to(HealthEndpoint::class.java), permitAll)
                authorize(HttpMethod.GET, "/gitproperties", permitAll)
                authorize("/v3/api-docs/**", permitAll)
                authorize("/swagger-ui/**", permitAll)
                authorize("/swagger-ui.html", permitAll)
                authorize(HttpMethod.GET, "/api/esport", permitAll)
                authorize(HttpMethod.POST, "/api/user", permitAll)
                authorize("/graphiql", permitAll)
                authorize("/graphql", permitAll)
                authorize("/messages", hasRole("USER"))
                authorize("/api/**", hasRole("USER"))
                authorize("/error", permitAll)
                authorize(HttpMethod.GET, "/stackoverflow/get-base-models", permitAll)
                authorize(access = authenticated)
            }
            exceptionHandling {
                authenticationEntryPoint = problemDetailAuthenticationEntryPoint
                accessDeniedHandler = problemDetailAccessDeniedHandler
            }
            oauth2ResourceServer {
                authenticationManagerResolver = tokenAuthenticationManagerResolver
                authenticationEntryPoint = problemDetailAuthenticationEntryPoint
                accessDeniedHandler = problemDetailAccessDeniedHandler
            }
        }
        return http.build()
    }
}
