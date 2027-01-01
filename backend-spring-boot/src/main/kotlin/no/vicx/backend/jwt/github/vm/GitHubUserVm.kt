package no.vicx.backend.jwt.github.vm

import com.fasterxml.jackson.annotation.JsonProperty

data class GitHubUserVm(
    val id: Long,
    val login: String = "",
    val name: String? = null,
    val email: String? = null,
    @JsonProperty("avatar_url") val avatarUrl: String? = null,
) {
    val isEmpty: Boolean
        get() =
            id == 0L &&
                login.isBlank() &&
                name.isNullOrBlank() &&
                email.isNullOrBlank() &&
                avatarUrl.isNullOrBlank()
}
