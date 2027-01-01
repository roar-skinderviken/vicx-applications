package no.vicx.ktor.error

import kotlinx.serialization.Serializable

@Serializable
data class ApiProblemDetail(
    val type: String,
    val title: String,
    val status: Int,
    val detail: String,
    val instance: String,
    val validationErrors: Map<String, String>? = null,
)
