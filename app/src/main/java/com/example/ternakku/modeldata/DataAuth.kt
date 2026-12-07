package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

// Body POST /auth/login
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)
// Body POST /auth/register
@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class DataUser(
    val id: String = "",
    val username: String = ""
)
@Serializable
data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: DataUser? = null
)
@Serializable
data class ErrorItem(
    val msg: String = ""
)
@Serializable
data class ErrorResponse(
    val message: String? = null,
    val errors: List<ErrorItem>? = null
)