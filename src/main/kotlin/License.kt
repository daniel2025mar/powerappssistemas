package com.example.powerappssistemas

import kotlinx.serialization.Serializable

@Serializable
data class License(
    val email: String,
    val key: String,
    val type: LicenseType
)

@Serializable
enum class LicenseType {
    FREE, PRO
}
