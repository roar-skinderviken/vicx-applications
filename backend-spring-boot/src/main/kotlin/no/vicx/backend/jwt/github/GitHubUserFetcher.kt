package no.vicx.backend.jwt.github

import no.vicx.backend.jwt.JwtUtils.BEARER_PREFIX
import no.vicx.backend.jwt.github.vm.GitHubUserResponseVm
import org.springframework.stereotype.Service

@Service
class GitHubUserFetcher(
    private val gitHubUserApi: GitHubUserApi,
) {
    fun fetchUser(token: String): GitHubUserResponseVm {
        val responseEntity = gitHubUserApi.fetchUser("$BEARER_PREFIX$token")

        val gitHubUserVm = checkNotNull(responseEntity.body) { "User is null" }
        check(!gitHubUserVm.isEmpty) { "User is empty" }

        val scopes = checkNotNull(
            responseEntity.headers.getFirst(SCOPES_HEADER),
        ) { "No scopes header found" }

        return GitHubUserResponseVm(
            user = gitHubUserVm,
            grantedScopes = scopes,
            token = token,
        )
    }

    companion object {
        @Suppress("UastIncorrectHttpHeaderInspection")
        const val SCOPES_HEADER = "X-OAuth-Scopes"
    }
}
