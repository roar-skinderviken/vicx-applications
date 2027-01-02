package no.vicx.backend.user.client

import no.vicx.backend.user.vm.RecaptchaResponseVm
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.service.annotation.HttpExchange
import org.springframework.web.service.annotation.PostExchange

@HttpExchange(accept = [MediaType.APPLICATION_JSON_VALUE])
interface RecaptchaApi {
    @PostExchange("/siteverify")
    fun verify(
        @RequestParam("secret") secret: String,
        @RequestParam("response") response: String,
    ): ResponseEntity<RecaptchaResponseVm>
}
