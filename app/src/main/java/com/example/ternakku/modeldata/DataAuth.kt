package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

// Body POST /auth/login
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)




