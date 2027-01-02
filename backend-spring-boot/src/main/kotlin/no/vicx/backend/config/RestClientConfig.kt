package no.vicx.backend.config

import no.vicx.backend.jwt.github.GitHubUserApi
import no.vicx.backend.user.client.RecaptchaApi
import org.springframework.context.annotation.Configuration
import org.springframework.web.service.registry.ImportHttpServices

internal const val RECAPTCHA_HTTP_SERVICE_GROUP = "recaptcha-api"
internal const val GITHUB_HTTP_SERVICE_GROUP = "github-api"

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = RECAPTCHA_HTTP_SERVICE_GROUP, types = [RecaptchaApi::class])
@ImportHttpServices(group = GITHUB_HTTP_SERVICE_GROUP, types = [GitHubUserApi::class])
class RestClientConfig
