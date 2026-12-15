package dev.lonean.vexmineplus.client.network.http.responses

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(val token: String)
