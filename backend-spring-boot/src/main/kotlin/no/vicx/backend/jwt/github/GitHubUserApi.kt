package no.vicx.backend.jwt.github

import no.vicx.backend.jwt.github.vm.GitHubUserVm
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.service.annotation.GetExchange
import org.springframework.web.service.annotation.HttpExchange

@HttpExchange(accept = [MediaType.APPLICATION_JSON_VALUE])
interface GitHubUserApi {
    @GetExchange("/user")
    fun fetchUser(
        @RequestHeader(HttpHeaders.AUTHORIZATION) authorization: String,
    ): ResponseEntity<GitHubUserVm>
}
