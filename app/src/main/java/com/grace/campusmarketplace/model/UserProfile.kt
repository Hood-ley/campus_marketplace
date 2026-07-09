package com.grace.campusmarketplace.model

data class UserProfile(
    val uid: String = "",
    val fullname: String = "",
    val email: String = "",
    val role: String = "student",
    val phoneNumber: String = "",
    val profileImageUrl: String = "",
    val hasAgreedToTax: Boolean = false
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "uid" to uid,
            "fullname" to fullname,
            "email" to email,
            "role" to role,
            "phoneNumber" to phoneNumber,
            "profileImageUrl" to profileImageUrl,
            "hasAgreedToTax" to hasAgreedToTax
        )
    }
}
